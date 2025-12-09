package org.example.practos81.controller;

import jakarta.validation.Valid;
import org.example.practos81.model.*;
import org.example.practos81.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ProductService productService;
    private final CustomerService customerService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final EmployeeService employeeService;

    @Autowired
    public AdminController(ProductService productService,
                          CustomerService customerService,
                          CategoryService categoryService,
                          SupplierService supplierService,
                          OrderService orderService,
                          PaymentService paymentService,
                          EmployeeService employeeService) {
        this.productService = productService;
        this.customerService = customerService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.employeeService = employeeService;
    }

    @GetMapping
    public String dashboard(Model model, Authentication authentication) {
        model.addAttribute("productsCount", productService.getAllProducts().size());
        model.addAttribute("customersCount", customerService.getAllCustomers().size());
        model.addAttribute("ordersCount", orderService.getAllOrders().size());
        model.addAttribute("employeesCount", employeeService.getAllEmployees().size());
        model.addAttribute("username", authentication != null ? authentication.getName() : "");
        return "admin/dashboard";
    }

    // ========== PRODUCTS ==========
    @GetMapping("/products")
    public String productsList(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/products/list";
    }

    @GetMapping("/products/new")
    public String productForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("suppliers", supplierService.getAllSuppliers());
        return "admin/products/form";
    }

    @GetMapping("/products/edit/{id}")
    public String productEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("suppliers", supplierService.getAllSuppliers());
        return "admin/products/form";
    }

    @PostMapping("/products")
    public String saveProduct(@Valid @ModelAttribute Product product, 
                            @RequestParam("category.categoryId") Long categoryId,
                            @RequestParam("supplier.supplierId") Long supplierId,
                            BindingResult result, 
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("suppliers", supplierService.getAllSuppliers());
            return "admin/products/form";
        }
        try {
            // Создаем объекты Category и Supplier с ID
            Category category = new Category();
            category.setCategoryId(categoryId);
            product.setCategory(category);
            
            Supplier supplier = new Supplier();
            supplier.setSupplierId(supplierId);
            product.setSupplier(supplier);
            
            if (product.getProductId() == null) {
                productService.createProduct(product);
                redirectAttributes.addFlashAttribute("successMessage", "Товар успешно создан");
            } else {
                productService.updateProduct(product.getProductId(), product);
                redirectAttributes.addFlashAttribute("successMessage", "Товар успешно обновлен");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
            return "redirect:/admin/products";
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Товар успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    // ========== CUSTOMERS ==========
    @GetMapping("/customers")
    public String customersList(Model model) {
        model.addAttribute("customers", customerService.getAllCustomers());
        return "admin/customers/list";
    }

    @GetMapping("/customers/new")
    public String customerForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "admin/customers/form";
    }

    @GetMapping("/customers/edit/{id}")
    public String customerEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.getCustomerById(id));
        return "admin/customers/form";
    }

    @PostMapping("/customers")
    public String saveCustomer(@Valid @ModelAttribute Customer customer,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/customers/form";
        }
        try {
            if (customer.getCustomerId() == null) {
                customerService.createCustomer(customer);
                redirectAttributes.addFlashAttribute("successMessage", "Покупатель успешно создан");
            } else {
                customerService.updateCustomer(customer.getCustomerId(), customer);
                redirectAttributes.addFlashAttribute("successMessage", "Покупатель успешно обновлен");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
            return "redirect:/admin/customers";
        }
        return "redirect:/admin/customers";
    }

    @PostMapping("/customers/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Покупатель успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/customers";
    }

    // ========== CATEGORIES ==========
    @GetMapping("/categories")
    public String categoriesList(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/categories/list";
    }

    @GetMapping("/categories/new")
    public String categoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/categories/form";
    }

    @GetMapping("/categories/edit/{id}")
    public String categoryEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(id));
        return "admin/categories/form";
    }

    @PostMapping("/categories")
    public String saveCategory(@Valid @ModelAttribute Category category,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/categories/form";
        }
        try {
            if (category.getCategoryId() == null) {
                categoryService.createCategory(category);
                redirectAttributes.addFlashAttribute("successMessage", "Категория успешно создана");
            } else {
                categoryService.updateCategory(category.getCategoryId(), category);
                redirectAttributes.addFlashAttribute("successMessage", "Категория успешно обновлена");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
            return "redirect:/admin/categories";
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Категория успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    // ========== SUPPLIERS ==========
    @GetMapping("/suppliers")
    public String suppliersList(Model model) {
        model.addAttribute("suppliers", supplierService.getAllSuppliers());
        return "admin/suppliers/list";
    }

    @GetMapping("/suppliers/new")
    public String supplierForm(Model model) {
        model.addAttribute("supplier", new Supplier());
        return "admin/suppliers/form";
    }

    @GetMapping("/suppliers/edit/{id}")
    public String supplierEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("supplier", supplierService.getSupplierById(id));
        return "admin/suppliers/form";
    }

    @PostMapping("/suppliers")
    public String saveSupplier(@Valid @ModelAttribute Supplier supplier,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/suppliers/form";
        }
        try {
            if (supplier.getSupplierId() == null) {
                supplierService.createSupplier(supplier);
                redirectAttributes.addFlashAttribute("successMessage", "Поставщик успешно создан");
            } else {
                supplierService.updateSupplier(supplier.getSupplierId(), supplier);
                redirectAttributes.addFlashAttribute("successMessage", "Поставщик успешно обновлен");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
            return "redirect:/admin/suppliers";
        }
        return "redirect:/admin/suppliers";
    }

    @PostMapping("/suppliers/delete/{id}")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            supplierService.deleteSupplier(id);
            redirectAttributes.addFlashAttribute("successMessage", "Поставщик успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/suppliers";
    }

    // ========== ORDERS ==========
    @GetMapping("/orders")
    public String ordersList(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/orders/list";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getOrderById(id));
        return "admin/orders/details";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                   @RequestParam String status,
                                   RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Статус заказа обновлен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/orders/delete/{id}")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(id);
            redirectAttributes.addFlashAttribute("successMessage", "Заказ успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    // ========== PAYMENTS ==========
    @GetMapping("/payments")
    public String paymentsList(Model model) {
        model.addAttribute("payments", paymentService.getAllPayments());
        return "admin/payments/list";
    }

    @PostMapping("/payments/{id}/status")
    public String updatePaymentStatus(@PathVariable Long id,
                                     @RequestParam String status,
                                     RedirectAttributes redirectAttributes) {
        try {
            paymentService.updatePaymentStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Статус платежа обновлен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
        }
        return "redirect:/admin/payments";
    }

    // ========== EMPLOYEES ==========
    @GetMapping("/employees")
    public String employeesList(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "admin/employees/list";
    }

    @GetMapping("/employees/new")
    public String employeeForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "admin/employees/form";
    }

    @GetMapping("/employees/edit/{id}")
    public String employeeEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("employee", employeeService.getEmployeeById(id));
        return "admin/employees/form";
    }

    @PostMapping("/employees")
    public String saveEmployee(@Valid @ModelAttribute Employee employee,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/employees/form";
        }
        try {
            if (employee.getEmployeeId() == null) {
                employeeService.createEmployee(employee);
                redirectAttributes.addFlashAttribute("successMessage", "Сотрудник успешно создан");
            } else {
                employeeService.updateEmployee(employee.getEmployeeId(), employee);
                redirectAttributes.addFlashAttribute("successMessage", "Сотрудник успешно обновлен");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
            return "redirect:/admin/employees";
        }
        return "redirect:/admin/employees";
    }

    @PostMapping("/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            employeeService.deleteEmployee(id);
            redirectAttributes.addFlashAttribute("successMessage", "Сотрудник успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/employees";
    }

    // ========== ADMIN CREATION ==========
    @GetMapping("/create-admin")
    public String createAdminForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "admin/create-admin";
    }

    @PostMapping("/create-admin")
    public String createAdmin(@Valid @ModelAttribute Employee employee,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/create-admin";
        }
        try {
            employeeService.createAdmin(employee);
            redirectAttributes.addFlashAttribute("successMessage", "Администратор успешно создан");
            return "redirect:/admin/employees";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка: " + e.getMessage());
            return "redirect:/admin/create-admin";
        }
    }
}

