import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private List<Customer> customers = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    static class Customer {
        private Long id;
        private String name;
        private String email;

        public Customer() {}
        public Customer(Long id, String name, String email) {
            this.id = id; this.name = name; this.email = email;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    // API 1: Chỉ dùng để TẠO MỚI khách hàng
    // POST /api/customers
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        customer.setId(nextId.getAndIncrement()); // tự sinh ID mới, không cần client gửi
        customers.add(customer);
        return new ResponseEntity<>(customer, HttpStatus.CREATED); // trả về 201
    }

    // API 2: Chỉ dùng để CẬP NHẬT khách hàng đã có
    // PUT /api/customers/1
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable Long id,
            @RequestBody Customer customer) {

        Optional<Customer> existingCustomer = customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (existingCustomer.isPresent()) {
            // Tìm thấy thì cập nhật
            Customer c = existingCustomer.get();
            c.setName(customer.getName());
            c.setEmail(customer.getEmail());
            return new ResponseEntity<>(c, HttpStatus.OK); // trả về 200
        } else {
            // Không tìm thấy thì báo lỗi 404, KHÔNG tạo mới
            return new ResponseEntity<>(HttpStatus.NOT_FOUND); // trả về 404
        }
    }

    // API lấy thông tin 1 khách hàng - giữ nguyên không sửa
    // GET /api/customers/1
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}
