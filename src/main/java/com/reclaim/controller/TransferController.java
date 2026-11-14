package com.reclaim.controller;

import com.reclaim.dto.OwnershipTransferDto;
import com.reclaim.model.OwnershipTransfer;
import com.reclaim.service.OwnershipTransferService;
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

    @PostMapping("/request")
    public ResponseEntity<OwnershipTransfer> requestTransfer(@RequestBody OwnershipTransferDto dto) {
        OwnershipTransfer transfer = transferService.requestTransfer(
                dto.getProductId(),
                dto.getFromUserId(),
                dto.getToEmail()
        );
        return new ResponseEntity<>(transfer, HttpStatus.CREATED);
    }

    @PostMapping("/accept")
    public ResponseEntity<OwnershipTransfer> acceptTransfer(@RequestBody Map<String, Object> body) {
        String transferCode = (String) body.get("transferCode");
        Long toUserId = body.containsKey("toUserId") && body.get("toUserId") != null 
                ? Long.valueOf(body.get("toUserId").toString()) 
                : null;

        OwnershipTransfer transfer = transferService.acceptTransfer(transferCode, toUserId);
        return ResponseEntity.ok(transfer);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<OwnershipTransfer>> getTransfersByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(transferService.getTransfersByProduct(productId));
    }
}
