package com.celestix.springEcom.service;

import com.celestix.springEcom.model.Product;
import com.celestix.springEcom.repository.ProductRepo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductService {
    @Autowired
    ProductRepo repo;

    @Autowired
    ChatClient chatClient;

    @Autowired
    AiImageGeneratorService aiImageService;

    @Autowired
    VectorStore vectorStore;

    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    public Product getProduct(int id) {
        return repo.findById(id).orElse(null);
    }

    public Product addOrUpdateProduct(Product product, MultipartFile imageFile) throws IOException {
        product.setImageName(imageFile.getOriginalFilename());
        product.setImageType(imageFile.getContentType());
        product.setImageData(imageFile.getBytes());
         Product product1= repo.save(product);
        String content = String.format("""
                
                Product Name: %s
                Description: %s
                Brand: %s
                Category: %s
                Price: %.2f
                Release Date: %s
                Available: %s
                Stock: %s
                """,
                product1.getName(),
                product1.getDescription(),
                product1.getBrand(),
                product1.getCategory(),
                product1.getPrice(),
                product1.getReleaseDate(),
                product1.isProductAvailable(),
                product1.getStockQuantity()
        );
        Document document = new Document(
                UUID.randomUUID().toString(),
                content,
                Map.of("productId", String.valueOf(product1.getId()))

        );

//         vectorStore.add(List.of(document));
        try {
            System.out.println("Document content: " + content);

            System.out.println(vectorStore.getClass().getName());

            vectorStore.add(List.of(document));

            System.out.println("Embedding saved successfully");

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
         return product1;
    }

    public void deleteProduct(int productId) {
        repo.deleteById(productId);
    }

    public List<Product> searchProduct(String keyword) {
        return repo.searchProduct(keyword);
    }

    public String generateDescription(String name, String category) {
        String description = String.format("""
                Write a concise professional product description for an e-commerce listing.
                
                Product Name : %s
                Category : %s
                
                Keep it simple engaging and highlighting its primary features or benefits.
                Avoid technical jargaon and keep it costumer friendly.
                Limit the description to 250 words characters maximum.
                """,name,category);

        String desc = chatClient.prompt(description)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();


        return desc;
    }



    public byte[] generateImage(String category,String name,String description)  {

        String imagePrompt = String.format("""
                Generate a highly realistic, professional-grade e-commerce product image.
                
                                     Product Details:
                                     - Category: %s
                                     - Name: '%s'
                                     - Description: %s
                
                                     Requirements:
                                     - Use a clean, minimalistic, white or very light grey background.
                                     - Ensure the product is well-lit with soft, natural-looking lighting.
                                     - Add realistic shadows and soft reflections to ground the product naturally.
                                     - No humans, brand logos, watermarks, or text overlays should be visible.
                                     - Showcase the product from its most flattering angle that highlights key features.
                                     - Ensure the product occupies a prominent position in the frame, centered or slightly off-centered.
                                     - Maintain a high resolution and sharpness, ensuring all textures, colors, and details are clear.
                                     - Follow the typical visual style of top e-commerce websites like Amazon, Flipkart, or Shopify.
                                     - Make the product appear life-like and professionally photographed in a studio setup.
                                     - The final image should look immediately ready for use on an e-commerce website without further editing.
                """,category,name,description);

        byte[] aiImage = aiImageService.generateImage(imagePrompt);
        return aiImage;

    }
}
