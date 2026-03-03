package com.jumbotail.shipping;

import com.jumbotail.shipping.entity.Customer;
import com.jumbotail.shipping.entity.Product;
import com.jumbotail.shipping.entity.Seller;
import com.jumbotail.shipping.entity.Warehouse;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RepositoryIntegrationTest {

    @Autowired
    private WarehouseRepository warehouseRepository;
    @Autowired
    private SellerRepository sellerRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CustomerRepository customerRepository;

    @Test
    @DisplayName("Should save and retrieve a Warehouse")
    void testWarehouseRepository() {
        Warehouse w = new Warehouse();
        w.setName("Test WH");
        w.setLat(10.0);
        w.setLng(20.0);
        w.setIsActive(true);

        Warehouse saved = warehouseRepository.save(w);
        assertThat(saved.getId()).isNotNull();

        List<Warehouse> active = warehouseRepository.findByIsActiveTrue();
        assertThat(active).hasSize(1);
        assertThat(active.get(0).getName()).isEqualTo("Test WH");
    }

    @Test
    @DisplayName("Should associate Product with Seller and retrieve by both IDs")
    void testProductAndSellerRepository() {
        Seller s = new Seller();
        s.setName("Test Seller");
        s.setLat(15.0);
        s.setLng(25.0);
        Seller savedSeller = sellerRepository.save(s);

        Product p = new Product();
        p.setSeller(savedSeller);
        p.setName("Test Product");
        p.setWeightKg(5.0);
        p.setSellingPrice(new BigDecimal("100"));
        Product savedProduct = productRepository.save(p);

        long pId = savedProduct.getId();
        long sId = savedSeller.getId();
        Optional<Product> found = productRepository.findByIdAndSellerId(pId, sId);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Product");
        assertThat(found.get().getSeller().getId()).isEqualTo(savedSeller.getId());
    }

    @Test
    @DisplayName("Should save and retrieve a Customer")
    void testCustomerRepository() {
        Customer c = new Customer();
        c.setName("Test Customer");
        c.setLat(12.0);
        c.setLng(77.0);
        c.setPhone("1234567890");

        Customer saved = customerRepository.save(c);
        assertThat(saved.getId()).isNotNull();

        long cId = saved.getId();
        Optional<Customer> found = customerRepository.findById(cId);
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Customer");
    }
}
