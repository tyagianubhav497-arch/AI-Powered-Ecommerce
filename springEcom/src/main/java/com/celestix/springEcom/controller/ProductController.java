package com.celestix.springEcom.controller;

import com.celestix.springEcom.model.Product;
import com.celestix.springEcom.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("api")
@CrossOrigin
public class ProductController {
    @Autowired
    ProductService service;

    @GetMapping("products")
    public ResponseEntity<List<Product>> getAllProducts() {
        return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK);
    }

    @GetMapping("product/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable int id) {
        Product product = service.getProduct(id);
        if (product != null) {
            return new ResponseEntity<>(product, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

    }


    @GetMapping("product/{id}/image")
    public ResponseEntity<?> getImageByProductId(@PathVariable("id") int productId){
        Product product = service.getProduct(productId);
        if(product!=null){
            return new ResponseEntity<>(product.getImageData(),HttpStatus.OK);
        } else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("product")
    public ResponseEntity<?> addProduct(@RequestPart("product") Product product, @RequestPart("imageFile") MultipartFile imageFile) {
        Product savedProduct = null;
        try {
            savedProduct = service.addOrUpdateProduct(product,imageFile);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(savedProduct,HttpStatus.CREATED);

    }
    @PutMapping("product/{id}")
    public ResponseEntity<?> updateProduct(@RequestPart("product") Product product, @RequestPart("imageFile") MultipartFile imageFile){
        Product updatedProduct = null;
        try {
            updatedProduct = service.addOrUpdateProduct(product,imageFile);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>("Updated",HttpStatus.CREATED);
    }
    @DeleteMapping("product/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable("id") int productId){
        Product noNeedProduct = service.getProduct(productId);
        if (noNeedProduct != null) {
            service.deleteProduct(productId);
            return new ResponseEntity<>("Deletion sucessfull",HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("products/search")
    public ResponseEntity<?> searchProducts(@RequestParam String keyword){
        List<Product> products = service.searchProduct(keyword);
        if(!products.isEmpty()){
            return new ResponseEntity<>(products,HttpStatus.OK);
        } else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

   @PostMapping("/product/generate-description")
    public ResponseEntity<String> generateDescription(@RequestParam String name , @RequestParam String category){
        try{
            String aiDesc = service.generateDescription(name,category);
            return new ResponseEntity(aiDesc,HttpStatus.OK);
        } catch(Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
   }

   @PostMapping("/product/generate-image")
    public ResponseEntity<?> generateImage(@RequestParam String name,@RequestParam String category, @RequestParam String description){
        try{
            byte[] aiImage = service.generateImage(name,category,description);
            return new ResponseEntity(aiImage,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }

}


}
