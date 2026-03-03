package com.jumbotail.shipping.config;

import com.jumbotail.shipping.entity.*;
import com.jumbotail.shipping.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * DataInitializer – seeds the database with realistic demo data on application
 * startup.
 *
 * Uses CommandLineRunner so it runs after the Spring context and JPA schema are
 * ready.
 * The check `if (sellerRepository.count() > 0) return` makes it idempotent.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    @Override
    @SuppressWarnings("null")
    public void run(String... args) {
        if (sellerRepository.count() > 0) {
            log.info("Database already seeded, skipping DataInitializer.");
            return;
        }

        log.info("Seeding demo data...");

        // ── Warehouses ─────────────────────────────────────────────────────
        Warehouse blr = warehouse("BLR_Warehouse", "Whitefield Industrial Area", "Bangalore", "Karnataka", "560066",
                12.99999, 37.923273, 50000);
        Warehouse mumb = warehouse("MUMB_Warehouse", "Bhiwandi Logistics Park", "Mumbai", "Maharashtra", "421302",
                11.99999, 27.923273, 75000);
        Warehouse del = warehouse("DEL_Warehouse", "Kundli Industrial Estate", "Delhi NCR", "Haryana", "131028",
                28.8600, 77.1200, 60000);
        warehouseRepository.save(blr);
        warehouseRepository.save(mumb);
        warehouseRepository.save(del);

        // ── Sellers ────────────────────────────────────────────────────────
        Seller nestle = seller("Nestle Seller", "nestle@seller.com", "9000000001",
                "Nestle Factory Rd", "Pune", "Maharashtra", "411001", 18.5204, 73.8567, "27AABCN1234D1Z5");
        Seller rice = seller("Rice Seller", "rice@seller.com", "9000000002",
                "Rice Mills Area", "Patna", "Bihar", "800001", 25.5941, 85.1376, "10AABCR5678E1Z3");
        Seller sugar = seller("Sugar Seller", "sugar@seller.com", "9000000003",
                "Sugar Belt Road", "Lucknow", "UP", "226001", 26.8467, 80.9462, "09AABCS9012F1Z1");
        sellerRepository.save(nestle);
        sellerRepository.save(rice);
        sellerRepository.save(sugar);

        // ── Products ───────────────────────────────────────────────────────
        productRepository.save(product(nestle, "Maggi 500g Packet", "Instant noodles family pack", "FMCG",
                "NESTLE-MAG-500", new BigDecimal("10"), 0.5, 10.0, 10.0, 10.0, 500));
        productRepository.save(product(nestle, "KitKat 4-Finger Box", "Chocolate wafer (20 units)", "FMCG",
                "NESTLE-KK-BOX", new BigDecimal("350"), 0.4, 20.0, 15.0, 8.0, 200));
        productRepository.save(product(rice, "Rice Bag 10Kg", "Basmati rice premium", "Grocery", "RICE-BAS-10KG",
                new BigDecimal("500"), 10.0, 100.0, 80.0, 50.0, 100));
        productRepository.save(product(sugar, "Sugar Bag 25Kg", "Refined white sugar", "Grocery", "SUGAR-REF-25KG",
                new BigDecimal("700"), 25.0, 100.0, 90.0, 60.0, 80));

        // ── Customers (Kirana stores) ──────────────────────────────────────
        customerRepository.save(customer("Shree Kirana Store", "9847000001", "shree@kirana.com", "12 MG Road", "Mysore",
                "Karnataka", "570001", 11.232, 23.445495));
        customerRepository.save(customer("Andheri Mini Mart", "9101000002", "andheri@mart.com", "45 Lokhandwala Rd",
                "Mumbai", "Maharashtra", "400053", 17.232, 33.445495));
        customerRepository.save(customer("Delhi Provisions", "9988000003", "delhi@prov.com", "8 Chandni Chowk", "Delhi",
                "Delhi", "110006", 28.6562, 77.2410));
        customerRepository.save(customer("Banashankari Store", "9876000004", "bsk@store.com", "23 BSK 2nd Stage",
                "Bangalore", "Karnataka", "560070", 12.9250, 77.5460));

        log.info("Demo data seeded successfully.");
    }

    // ── Builder helpers ────────────────────────────────────────────────────

    private Warehouse warehouse(String name, String address, String city, String state,
            String pincode, double lat, double lng, int capacity) {
        Warehouse w = new Warehouse();
        w.setName(name);
        w.setAddress(address);
        w.setCity(city);
        w.setState(state);
        w.setPincode(pincode);
        w.setLat(lat);
        w.setLng(lng);
        w.setCapacitySqft(capacity);
        w.setIsActive(true);
        return w;
    }

    private Seller seller(String name, String email, String phone, String address,
            String city, String state, String pincode,
            double lat, double lng, String gstin) {
        Seller s = new Seller();
        s.setName(name);
        s.setEmail(email);
        s.setPhone(phone);
        s.setAddress(address);
        s.setCity(city);
        s.setState(state);
        s.setPincode(pincode);
        s.setLat(lat);
        s.setLng(lng);
        s.setGstin(gstin);
        return s;
    }

    private Product product(Seller seller, String name, String desc, String category,
            String sku, BigDecimal price, double weight,
            double l, double w, double h, int stock) {
        Product p = new Product();
        p.setSeller(seller);
        p.setName(name);
        p.setDescription(desc);
        p.setCategory(category);
        p.setSku(sku);
        p.setSellingPrice(price);
        p.setWeightKg(weight);
        p.setDimLengthCm(l);
        p.setDimWidthCm(w);
        p.setDimHeightCm(h);
        p.setStockQty(stock);
        return p;
    }

    private Customer customer(String name, String phone, String email, String address,
            String city, String state, String pincode,
            double lat, double lng) {
        Customer c = new Customer();
        c.setName(name);
        c.setPhone(phone);
        c.setEmail(email);
        c.setAddress(address);
        c.setCity(city);
        c.setState(state);
        c.setPincode(pincode);
        c.setLat(lat);
        c.setLng(lng);
        return c;
    }
}
