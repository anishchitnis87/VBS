package com.vbs.demo.controller;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired UserRepo userRepo;
    @Autowired HistoryRepo historyRepo;
    @Autowired TransactionRepo transactionRepo;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        if (userRepo.findByUsername(user.getUsername()) != null)
            return ResponseEntity.badRequest().body("Username already taken");
        if (userRepo.findByEmail(user.getEmail()) != null)
            return ResponseEntity.badRequest().body("Email already registered");

        userRepo.save(user);
        return ResponseEntity.ok("Signup Successfully");
    }


    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginDto dto) {
        User user = userRepo.findByUsername(dto.getUsername());
        if (user == null)
            return ResponseEntity.badRequest().body("User not found");
        if (!dto.getPassword().equals(user.getPassword()))
            return ResponseEntity.badRequest().body("Password incorrect");
        if (!dto.getRole().equals(user.getRole()))
            return ResponseEntity.badRequest().body("Role incorrect");

        return ResponseEntity.ok(String.valueOf(user.getId()));
    }

    @GetMapping("/get-details/{id}")
    public ResponseEntity<DisplayDto> getDetails(@PathVariable Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        DisplayDto dto = new DisplayDto();
        dto.setName(user.getName());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setBalance(user.getBalance());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/update")
    public ResponseEntity<String> update(@RequestBody UpdateDto dto) {
        User user = userRepo.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        switch (dto.getKey()) {
            case "name" -> {
                if (dto.getValue().equals(user.getName()))
                    return ResponseEntity.badRequest().body("Name cannot be the same");
                user.setName(dto.getValue());
            }
            case "password" -> {
                if (dto.getValue().equals(user.getPassword()))
                    return ResponseEntity.badRequest().body("Password cannot be the same");
                user.setPassword(dto.getValue());
            }
            case "email" -> {
                if (dto.getValue().equals(user.getEmail()))
                    return ResponseEntity.badRequest().body("Email cannot be the same");
                User existing = userRepo.findByEmail(dto.getValue());
                if (existing != null)
                    return ResponseEntity.badRequest().body("Email already in use");
                user.setEmail(dto.getValue());
            }
            default -> {
                return ResponseEntity.badRequest().body("Invalid field");
            }
        }

        userRepo.save(user);
        return ResponseEntity.ok("Updated successfully");
    }

    @PostMapping("/add/{adminId}")
    public ResponseEntity<String> addUser(@RequestBody User user, @PathVariable Long adminId) {
        if (userRepo.findByUsername(user.getUsername()) != null)
            return ResponseEntity.badRequest().body("Username already taken");

        userRepo.save(user);

        if (user.getBalance() > 0) {
            Transaction t = new Transaction();
            t.setAmount(user.getBalance());
            t.setCurrBalance(user.getBalance());
            t.setDescription("Opening balance — ₹" + user.getBalance() + " credited");
            t.setUserId(user.getId());
            t.setDate(LocalDateTime.now());
            transactionRepo.save(t);
        }

        History h = new History();
        h.setDescription("Admin #" + adminId + " created user @" + user.getUsername());
        h.setDate(LocalDateTime.now());
        historyRepo.save(h);

        return ResponseEntity.ok("User added successfully");
    }



    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long userId,
            @PathVariable Long adminId) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getBalance() > 0)
            return ResponseEntity.badRequest().body("Cannot delete — user has a non-zero balance");

        History h = new History();
        h.setDescription("Admin #" + adminId + " deleted user @" + user.getUsername());
        h.setDate(LocalDateTime.now());
        historyRepo.save(h);

        userRepo.delete(user);
        return ResponseEntity.ok("User deleted successfully");
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers(
            @RequestParam(defaultValue = "name")  String sortBy,
            @RequestParam(defaultValue = "asc")   String order) {

        Sort sort = order.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        List<User> customers = userRepo.findAll(sort).stream()
                .filter(u -> "customer".equals(u.getRole()))
                .toList();

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/users/{keyword}")
    public ResponseEntity<List<User>> searchUsers(@PathVariable String keyword) {
        return ResponseEntity.ok(
                userRepo.findByUsernameContainingIgnoreCaseAndRole(keyword, "customer")
        );
    }
}
