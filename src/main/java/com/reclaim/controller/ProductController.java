package com.reclaim.controller;

import com.reclaim.dto.ProductPassportDto;
import com.reclaim.dto.ProductRegistrationDto;
import com.reclaim.model.Product;
import com.reclaim.service.ProductService;
import com.reclaim.service.QrCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private QrCodeService qrCodeService;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PostMapping
    public ResponseEntity<Product> registerProduct(@RequestBody ProductRegistrationDto dto) {
        Product product = productService.registerProduct(dto);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductPassportDto> getProductPassport(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "false") boolean buyerMode) {
        return productService.getProductById(id)
                .map(product -> ResponseEntity.ok(productService.getProductPassport(product, buyerMode)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/qr/{qrToken}")
    public ResponseEntity<ProductPassportDto> getProductPassportByQr(
            @PathVariable String qrToken,
            @RequestParam(required = false, defaultValue = "false") boolean buyerMode) {
        return productService.getProductByQrToken(qrToken)
                .map(product -> ResponseEntity.ok(productService.getProductPassport(product, buyerMode)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/serial/{serialNumber}")
    public ResponseEntity<ProductPassportDto> getProductPassportBySerial(
            @PathVariable String serialNumber,
            @RequestParam(required = false, defaultValue = "false") boolean buyerMode) {
        return productService.getProductBySerialNumber(serialNumber)
                .map(product -> ResponseEntity.ok(productService.getProductPassport(product, buyerMode)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/{id}/qr-image", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getProductQrImage(
            @PathVariable Long id,
            @RequestParam(defaultValue = "300") int size) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // QR data links to the passport URL or product token
        String qrContent = "https://reclaim.org/passport/" + product.getQrToken();
        byte[] qrBytes = qrCodeService.generateQrCodeImage(qrContent, size, size);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentDispositionFormData("inline", "qr-" + product.getQrToken() + ".png");
        return new ResponseEntity<>(qrBytes, headers, HttpStatus.OK);
    }
}
