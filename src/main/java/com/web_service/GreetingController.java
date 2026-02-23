package com.web_service;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.web_service.security.CustomUserDetails;

@Controller
public class GreetingController implements WebMvcConfigurer{


	@GetMapping("/greeting")
	public String greeting(@AuthenticationPrincipal CustomUserDetails user, Model model) {
		model.addAttribute("name", user.getRol());
		return "greeting";
	}
	@GetMapping("/")
	public String index(@RequestParam(name="name", required=false, defaultValue="World") String name, Model model) {
		model.addAttribute("name", name);
		return "index";
	}

	
	@GetMapping("/login")
	public String login() {
		return "login";
	}
	
	@GetMapping("/logout")
	public String logout() {
		return "logout";
	}
	@GetMapping("/admin/paradas")
	public String paradas() {
		return "admin/paradas";
	}
	@GetMapping("/admin/naves")
	public String naves() {
		return "admin/naves";
	}
	@GetMapping("/admin/lineas")
	public String lineas() {
		return "admin/lineas";
	}
	@GetMapping("/admin/usuarios")
	public String usuarios() {
		return "admin/usuarios";
	}
	@GetMapping("/admin/materiales")
	public String materiales() {
		return "admin/materiales";
	}
	@GetMapping("/linea")
	public String linea() {
		return "linea";
	}
	@GetMapping("/almacen")
	public String almacen() {
		return "almacen";
	}
	
	@GetMapping("/admin/pedidos")
	public String adminPedidos() {
		return "admin/adminPedidos";
	}
	
	@GetMapping("/admin/log")
	public String adminLog() {
		return "admin/log";
	}

}