package dev.den15.banking.controller.rest.customer.v1;

import dev.den15.banking.controller.rest.customer.v1.dto.CustomerShowResponseDTO;
import dev.den15.banking.controller.rest.customer.v1.dto.UserSummaryResponseDTO;
import dev.den15.banking.domain.customer.entity.Customer;
import dev.den15.banking.domain.customer.service.CustomerService;
import dev.den15.banking.domain.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(
    name = "Customers",
    description = "CRUD клиента."
)
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Operation(
        summary = "Получить клиента с пользователем по ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<CustomerShowResponseDTO> showUser(
            @PathVariable
            Long id
    ) {
        Customer customer = customerService.getCustomerWithUserById(id);
        User user = customer.getUser();

        UserSummaryResponseDTO userResponseDTO = new UserSummaryResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getMiddleName(),
                user.getLastName(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );

        CustomerShowResponseDTO customerResponseDTO = new CustomerShowResponseDTO(
                customer.getId(),
                userResponseDTO,
                customer.getPhone(),
                customer.getAddress(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );

        return ResponseEntity.ok(customerResponseDTO);
    }
}
