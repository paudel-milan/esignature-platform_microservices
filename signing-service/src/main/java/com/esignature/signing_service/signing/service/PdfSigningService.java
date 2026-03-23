package com.esignature.signing_service.signing.service;

import org.springframework.stereotype.Service;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;

import lombok.*;

import java.security.*;
import java.security.cert.Certificate;
import java.io.FileInputStream;

import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.signatures.*;

import java.io.FileOutputStream;

import com.itextpdf.kernel.pdf.StampingProperties;
import com.esignature.signing_service.signing.client.DocumentClient;
import com.itextpdf.kernel.geom.Rectangle; 
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import com.esignature.signing_service.util.FileMultipartFile;
// import com.example.e_signature_Platform.document.service.StorageService;
// import com.example.e_signature_Platform.common.util.FileMultipartFile;




@RequiredArgsConstructor
@Service
public class PdfSigningService {

    // private static final String KEYSTORE_PATH = "src/main/resources/certs/esignature.p12";
    // private static final String KEYSTORE_PASSWORD = "123456";

    @Value("${signing.keystore.path}")
    private org.springframework.core.io.Resource keystoreResource;

    @Value("${signing.keystore.password}")
    private String keystorePassword;

    private final DocumentClient documentClient;

    // private final StorageService storageService;

    public String signPdf(String inputPath) throws Exception{

        Security.addProvider(new BouncyCastleProvider());

        File inputTempFile=null;
        File outputTempFile=null;

        try{
            //Need to download the file from Minio to a temp loc
            //Get the file stream from document-service via feign
            feign.Response response=documentClient.downloadFile(inputPath);
            // InputStream is=storageService.download(inputPath);
            InputStream is = response.body().asInputStream();

            //created the 2 temp file one for input and one for output
            inputTempFile=File.createTempFile("unsigned_",".pdf");
            outputTempFile=File.createTempFile("signed_",".pdf");

            //Save the minio stream into input temp file
            Files.copy(is,inputTempFile.toPath(),StandardCopyOption.REPLACE_EXISTING);

            //Load teh keystore from java keystore
            KeyStore keyStore=KeyStore.getInstance("PKCS12");

            // keyStore.load(new FileInputStream(KEYSTORE_PATH),KEYSTORE_PASSWORD.toCharArray());
            try(InputStream ksStream=keystoreResource.getInputStream()){
                keyStore.load(ksStream,keystorePassword.toCharArray());
            }

            String alias=keyStore.aliases().nextElement();
            PrivateKey privateKey=(PrivateKey) keyStore.getKey(alias,keystorePassword.toCharArray());

            Certificate[] chain=keyStore.getCertificateChain(alias);


            //Now we need to sign the PDF wusing itext librabry
            PdfReader reader=new PdfReader(inputTempFile.getAbsolutePath());
            PdfSigner signer=new PdfSigner(reader,new FileOutputStream(outputTempFile),new StampingProperties());

            PdfSignatureAppearance appearance=signer.getSignatureAppearance();

            //For visibe signature content so that the user will know that the doc is correctly signed
            Rectangle pageSize = signer.getDocument().getPage(1).getPageSize();
            float width = 150;
            float height = 50;
            float margin = 20;
            Rectangle rect = new Rectangle(
                pageSize.getWidth() - width - margin, 
                pageSize.getHeight() - height - margin, 
                width, 
                height
            );

            appearance.setPageRect(rect);
            appearance.setPageNumber(1);
            appearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.DESCRIPTION); 

            //After this: The work to digitally store the signature metadata in the doc
            
            appearance.setReason("Document signed digitally");

            appearance.setLocation("India");

            signer.setFieldName("signature");

            //For Digital signature using private and certificate chain extracted from keystore
            IExternalSignature pks=new PrivateKeySignature(privateKey, DigestAlgorithms.SHA256, BouncyCastleProvider.PROVIDER_NAME);

            IExternalDigest digest=new BouncyCastleDigest();

            signer.signDetached(digest,pks,chain,null,null,null,0,PdfSigner.CryptoStandard.CMS);

            reader.close();

            String signedPath=inputPath.replace(".pdf","_signed.pdf");


            documentClient.uploadSignedFile(new FileMultipartFile(outputTempFile,signedPath,"application/pdf"),signedPath);

            return signedPath;
        }finally{
               if (inputTempFile != null && inputTempFile.exists()) inputTempFile.delete();
                if (outputTempFile != null && outputTempFile.exists()) outputTempFile.delete();
        }
        
        
    }
}
