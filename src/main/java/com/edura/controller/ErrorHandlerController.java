package com.edura.controller;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@CrossOrigin(origins = "http://localhost:8085")
public class ErrorHandlerController implements ErrorController {

	
    @GetMapping("/error")
    public  String error() {
    	return "error";
    }
}