package com.reclaim.controller;

import com.reclaim.dto.ProductPassportDto;
import com.reclaim.dto.ProductRegistrationDto;
import com.reclaim.model.Product;
import com.reclaim.service.ProductService;
import com.reclaim.service.QrCodeService;
import com.reclaim.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private QrCodeService qrCodeService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PostMapping
    public ResponseEntity<Product> registerProduct(
            @RequestBody ProductRegistrationDto dto,
            HttpSession session) {
        AuthController.enforceRoleIfAuthenticated(session, userService, "ADMIN");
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
            @RequestParam(defaultValue = "300") int size,
            HttpServletRequest request) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        String qrContent = buildPassportQrUrl(request, product.getQrToken());
        byte[] qrBytes = qrCodeService.generateQrCodeImage(qrContent, size, size);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentDispositionFormData("inline", "qr-" + product.getQrToken() + ".png");
        return new ResponseEntity<>(qrBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/{id}/qr-url")
    public ResponseEntity<Map<String, String>> getProductQrUrl(
            @PathVariable Long id,
            HttpServletRequest request) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ResponseEntity.ok(Map.of(
                "qrToken", product.getQrToken(),
                "qrUrl", buildPassportQrUrl(request, product.getQrToken())
        ));
    }

    private String buildPassportQrUrl(HttpServletRequest request, String qrToken) {
        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        String forwardedHost = request.getHeader("X-Forwarded-Host");

        String scheme = (forwardedProto != null && !forwardedProto.isBlank()) ? forwardedProto.split(",")[0].trim() : request.getScheme();
        String host = (forwardedHost != null && !forwardedHost.isBlank()) ? forwardedHost.split(",")[0].trim() : null;

        if (host == null) {
            String serverName = request.getServerName();
            int port = request.getServerPort();
            if ("localhost".equalsIgnoreCase(serverName) || "127.0.0.1".equals(serverName)) {
                String lanIp = detectLanIp();
                if (lanIp != null) {
                    serverName = lanIp;
                }
            }
            boolean standardPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                    || ("https".equalsIgnoreCase(scheme) && port == 443);
            host = standardPort ? serverName : serverName + ":" + port;
        }

        return scheme + "://" + host + "/passport.html?token=" + qrToken + "&buyerMode=true";
    }

    private String detectLanIp() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp() || iface.isVirtual()) continue;
                String name = iface.getDisplayName().toLowerCase();
                if (name.contains("virtual") || name.contains("vmware") || name.contains("hyper-v") || name.contains("wsl")) {
                    continue;
                }
                Enumeration<InetAddress> addrs = iface.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && addr.isSiteLocalAddress() && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
