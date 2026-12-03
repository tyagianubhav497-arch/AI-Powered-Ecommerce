package com.celestix.springEcom.service;


import org.springframework.ai.google.genai.image.GoogleGenAiImageOptions;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
public class AiImageGeneratorService {
    private final ImageModel imageModel;

    public AiImageGeneratorService(ImageModel imageModel) {
        this.imageModel = imageModel;
    }


    public byte[] generateImage(String imagePrompt) {
        GoogleGenAiImageOptions options = GoogleGenAiImageOptions
                .builder()
                .n(1)
                .aspectRatio("1:1")
                .imageSize("512")
                .build();

        ImagePrompt aiimagePrompt = new ImagePrompt(imagePrompt, options);
        ImageResponse response = imageModel.call(aiimagePrompt);

        String base64 = response.getResult().getOutput().getB64Json();
        return Base64.getDecoder().decode(base64);
    }
}
