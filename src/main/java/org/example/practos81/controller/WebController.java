package org.example.practos81.controller;

import jakarta.validation.Valid;
import org.example.practos81.model.Category;
import org.example.practos81.model.Employee;
import org.example.practos81.model.Product;
import org.example.practos81.service.CategoryService;
import org.example.practos81.service.EmployeeService;
import org.example.practos81.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class WebController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final EmployeeService employeeService;

    @Autowired
    public WebController(ProductService productService, CategoryService categoryService, EmployeeService employeeService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.employeeService = employeeService;
    }

    @GetMapping("/")
    public String index(Model model, Authentication authentication) {
        List<Product> products = productService.getAvailableProducts();
        List<Category> categories = categoryService.getAllCategories();
        
        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("isAuthenticated", authentication != null);
        
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        
        return "index";
    }

    @GetMapping("/products")
    public String products(@RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) String search,
                          Model model) {
        List<Product> products;
        
        if (categoryId != null) {
            products = productService.getProductsByCategory(categoryId);
        } else if (search != null && !search.isEmpty()) {
            products = productService.searchProducts(search);
        } else {
            products = productService.getAllProducts();
        }
        
        List<Category> categories = categoryService.getAllCategories();
        
        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("searchQuery", search);
        
        return "products";
    }

    @GetMapping("/products/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        return "product-details";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/setup-admin")
    public String setupAdmin(Model model) {
        // Проверяем, есть ли уже админы в системе
        if (employeeService.hasAdminUsers()) {
            model.addAttribute("error", "Администраторы уже существуют в системе. Используйте форму входа.");
            return "error";
        }
        model.addAttribute("employee", new Employee());
        return "setup-admin";
    }

    @PostMapping("/setup-admin")
    public String setupAdmin(@Valid @ModelAttribute Employee employee,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        // Проверяем, есть ли уже админы в системе
        if (employeeService.hasAdminUsers()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Администраторы уже существуют в системе.");
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            return "setup-admin";
        }

        try {
            employeeService.createAdmin(employee);
            redirectAttributes.addFlashAttribute("successMessage", "Администратор успешно создан! Теперь вы можете войти в систему.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
            return "redirect:/setup-admin";
        }
    }
}

