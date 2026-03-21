package com.vbs.demo.controller;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired UserRepo userRepo;
    @Autowired TransactionRepo transactionRepo;

    @PostMapping("/deposit")
    public ResponseEntity<String> deposit(@RequestBody TransactionDto dto) {
        if (dto.getAmount() <= 0)
            return ResponseEntity.badRequest().body("Amount must be greater than zero");

        User user = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setBalance(user.getBalance() + dto.getAmount());
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(dto.getAmount());
        t.setCurrBalance(user.getBalance());
        t.setDescription("₹" + dto.getAmount() + " deposited successfully");
        t.setUserId(user.getId());
        t.setDate(LocalDateTime.now());
        transactionRepo.save(t);

        return ResponseEntity.ok("₹" + dto.getAmount() + " deposited successfully");
    }

    @PostMapping("/withdraw")
    public ResponseEntity<String> withdraw(@RequestBody TransactionDto dto) {
        if (dto.getAmount() <= 0)
            return ResponseEntity.badRequest().body("Amount must be greater than zero");

        User user = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getBalance() < dto.getAmount())
            return ResponseEntity.badRequest().body("Insufficient balance");

        user.setBalance(user.getBalance() - dto.getAmount());
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(-dto.getAmount());
        t.setCurrBalance(user.getBalance());
        t.setDescription("₹" + dto.getAmount() + " withdrawn successfully");
        t.setUserId(user.getId());
        t.setDate(LocalDateTime.now());
        transactionRepo.save(t);

        return ResponseEntity.ok("₹" + dto.getAmount() + " withdrawn successfully");
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestBody TransferDto dto) {
        if (dto.getAmount() <= 0)
            return ResponseEntity.badRequest().body("Amount must be greater than zero");

        User sender = userRepo.findById(dto.getFromUserId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        User receiver = userRepo.findByUsername(dto.getToUsername());
        if (receiver == null)
            return ResponseEntity.badRequest().body("Recipient not found");

        if (sender.getId().equals(receiver.getId()))
            return ResponseEntity.badRequest().body("Cannot transfer to yourself");

        if (sender.getBalance() < dto.getAmount())
            return ResponseEntity.badRequest().body("Insufficient balance");

        String note = (dto.getDescription() != null && !dto.getDescription().isBlank())
                ? dto.getDescription()
                : "Transfer";

        sender.setBalance(sender.getBalance() - dto.getAmount());
        userRepo.save(sender);

        Transaction debit = new Transaction();
        debit.setAmount(-dto.getAmount());
        debit.setCurrBalance(sender.getBalance());
        debit.setDescription(note + " → @" + receiver.getUsername());
        debit.setUserId(sender.getId());
        debit.setDate(LocalDateTime.now());
        transactionRepo.save(debit);

        receiver.setBalance(receiver.getBalance() + dto.getAmount());
        userRepo.save(receiver);

        Transaction credit = new Transaction();
        credit.setAmount(dto.getAmount());
        credit.setCurrBalance(receiver.getBalance());
        credit.setDescription(note + " ← @" + sender.getUsername());
        credit.setUserId(receiver.getId());
        credit.setDate(LocalDateTime.now());
        transactionRepo.save(credit);

        return ResponseEntity.ok("₹" + dto.getAmount() + " transferred to @" + receiver.getUsername() + " successfully");
    }

    @GetMapping("/passbook/{userId}")
    public ResponseEntity<List<Transaction>> getPassbook(@PathVariable Long userId) {
        return ResponseEntity.ok(transactionRepo.findByUserIdOrderByDateDesc(userId));
    }
}
