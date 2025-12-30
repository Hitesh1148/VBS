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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;

    @PostMapping("/register") // func ko activate karne ki condition ek toh post aur end-point
    public String register (@RequestBody User user)
    {
        userRepo.save(user);
        return "Signup Successful";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByusername(u.getUsername()); //filter karta hai DB ko aur ek user nikalega
        if (user==null)
        {
            return "User not found";
        }
        if (!u.getPassword().equals(user.getPassword()))
        {
            return "Password is incorrect";
        }
        if (!u.getRole().equals(user.getRole()))
        {
            return "Role is incorrect";
        }
        return String.valueOf(user.getId());

    }

    @GetMapping("/get-details/{id}") //variable ko {} mai likhte  hai
    public DisplayDto display (@PathVariable int id) //  function ka data type uske return se samajta hai obj ka datatype usika ka class hota hai
    {
        User user = userRepo.findById( id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;//class ko return nhi kar sakte or ek se jyda return karne keliye obj use karte hai

    }
    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("Not found"));

        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if(obj.getValue().equals(user.getName())) return "Cannot be same";
            user.setName(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("password"))
        {
            if(obj.getValue().equals(user.getPassword())) return "Cannot be same";
            user.setPassword(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("email"))
        {
            if(obj.getValue().equals(user.getEmail())) return "Cannot be same";
            User user2 = userRepo.findByEmail(obj.getValue()); //same email already kisi aur ka exists karta hoga uska exception
            if(user2 != null) return "Email already Exists"; // agar email exists kar raha hai toh user2 mai change ayega toh excption OR agar null aya matlab same email id exists nhi karti
            user.setEmail(obj.getValue());
        }
        else
        {
            return "Invalid key";
        }
        userRepo.save(user);
        return "Updated Successfully ";
    }

    @PostMapping("/add/{adminId}") //
    public String add (@RequestBody User user , @PathVariable int adminId) //
    {
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" Created user " + user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);

        if (user.getBalance()>0) // admin initial balance dal raha hai toh passbook mai entry karne keliye likha hai condition
        {
            User user2 = userRepo.findByusername(user.getUsername());
            Transaction t = new Transaction();
            t.setAmount(user.getBalance());
            t.setCurrBalance(user.getBalance());
            t.setDescription("Rs"+user.getBalance()+" deposit Successful");
            t.setUserId(user2.getId());
            transactionRepo.save(t);
        }
        return "Added Successfully";
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}") //delete get post nhi hota, userid ka use user ko found karne keliye aur adminid ka kam show karne keliye kisne delete kiya hai
    public String delete(@PathVariable int userId , @PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("Not found"));
        if(user.getBalance()>0)
        {
            return "Balance should be zero";
        }

        History h1 = new History();
        h1.setDescription("Admin "+adminId+" deleted user "+user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User Deleted Successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestParam  String sortBy , @RequestParam String order) //Requestparam matlab option work hua toh thik aur nhi hua toh bhi thik
    {
        Sort sort ;
        if(order.equalsIgnoreCase("desc"))
        {
            sort = Sort.by(sortBy).descending(); //sort.by predifined method hai sorting keliye
        }
        else
        {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}") //searching keliye banaya taki adha nam dake bhi user milsake
    public List<User> getUser(@PathVariable String keyword)
    {
        return userRepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
}
