package com.reclaim.controller;

import com.reclaim.dto.OwnershipTransferDto;
import com.reclaim.model.OwnershipTransfer;
import com.reclaim.model.User;
import com.reclaim.service.OwnershipTransferService;
import com.reclaim.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transfers")
@CrossOrigin(origins = "*")
public class TransferController {

    @Autowired
    private OwnershipTransferService transferService;

    @Autowired
    private UserService userService;

    @PostMapping("/request")
    public ResponseEntity<OwnershipTransfer> requestTransfer(
            @RequestBody OwnershipTransferDto dto,
            HttpSession session) {
        User currentUser = AuthController.enforceRoleIfAuthenticated(session, userService, "CUSTOMER");
        Long fromUserId = dto.getFromUserId() != null ? dto.getFromUserId() : currentUser.getId();
        OwnershipTransfer transfer = transferService.requestTransfer(
                dto.getProductId(),
                fromUserId,
                dto.getToEmail()
        );
        return new ResponseEntity<>(transfer, HttpStatus.CREATED);
    }

    @PostMapping("/accept")
    public ResponseEntity<OwnershipTransfer> acceptTransfer(
            @RequestBody Map<String, Object> body,
            HttpSession session) {
        User currentUser = AuthController.enforceRoleIfAuthenticated(session, userService, "CUSTOMER");
        String transferCode = (String) body.get("transferCode");
        Long toUserId = body.containsKey("toUserId") && body.get("toUserId") != null
                ? Long.valueOf(body.get("toUserId").toString())
                : currentUser.getId();

        OwnershipTransfer transfer = transferService.acceptTransfer(transferCode, toUserId);
        return ResponseEntity.ok(transfer);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<OwnershipTransfer>> getTransfersByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(transferService.getTransfersByProduct(productId));
    }
}
