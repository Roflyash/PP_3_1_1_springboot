package web.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import web.model.User;
import web.service.UserService;
import javax.validation.Valid;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/users")
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public String showUsers(Model model,
							@RequestParam(required = false) String error,
							@ModelAttribute("editUser") User editUser) {
		if (error != null) {
			model.addAttribute("error", error);
		}
		model.addAttribute("users", userService.getAllUsers());
		if (!model.containsAttribute("newUser")) {
			model.addAttribute("newUser", new User());
		}
		return "users";
	}

	@PostMapping("/save")
	public String saveUser(@Valid @ModelAttribute("newUser") User user,
						   BindingResult bindingResult,
						   RedirectAttributes redirectAttributes) {

		if (bindingResult.hasErrors()) {
			redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.newUser", bindingResult);
			redirectAttributes.addFlashAttribute("newUser", user);
			redirectAttributes.addAttribute("error", getValidationErrors(bindingResult));
			return "redirect:/users";
		}

		try {
			userService.registerUser(user);
			return "redirect:/users";
		} catch (DataIntegrityViolationException e) {
			redirectAttributes.addAttribute("error", "Пользователь с таким email уже существует");
			return "redirect:/users";
		} catch (Exception e) {
			redirectAttributes.addAttribute("error", "Ошибка при сохранении: " + e.getMessage());
			return "redirect:/users";
		}
	}

	@PostMapping("/update")
	public String updateUser(@Valid @ModelAttribute("editUser") User user,
							 BindingResult bindingResult,
							 RedirectAttributes redirectAttributes) {

		if (bindingResult.hasErrors()) {
			redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.editUser", bindingResult);
			redirectAttributes.addFlashAttribute("editUser", user);
			redirectAttributes.addAttribute("error", getValidationErrors(bindingResult));
			return "redirect:/users";
		}

		try {
			userService.updateUser(user);
			return "redirect:/users";
		} catch (DataIntegrityViolationException e) {
			redirectAttributes.addAttribute("error", "Пользователь с таким email уже существует");
			return "redirect:/users";
		} catch (Exception e) {
			redirectAttributes.addAttribute("error", "Ошибка при обновлении: " + e.getMessage());
			return "redirect:/users";
		}
	}

	@PostMapping("/delete")
	public String deleteUser(@RequestParam Long id, RedirectAttributes redirectAttributes) {
		try {
			userService.deleteUser(id);
		} catch (Exception e) {
			redirectAttributes.addAttribute("error", "Ошибка при удалении: " + e.getMessage());
		}
		return "redirect:/users";
	}

	private String getValidationErrors(BindingResult bindingResult) {
		return bindingResult.getFieldErrors().stream()
				.map(error -> {
					switch (error.getField()) {
						case "name": return "Имя должно быть от 2 до 50 символов";
						case "email": return "Введите корректный email";
						case "age": return "Возраст должен быть от 1 до 120 лет";
						default: return error.getDefaultMessage();
					}
				})
				.collect(Collectors.joining(", "));
	}
}