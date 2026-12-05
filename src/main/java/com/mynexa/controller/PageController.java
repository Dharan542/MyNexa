package com.mynexa.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class PageController {
	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("message", "Hello, World!");
		return "redirect:/home";
	}
	@GetMapping("/home")
	public String home(Model model) {
		model.addAttribute("message", "Hello, World!");
		return "home";
	}
}