package com.moniq.api;

import com.moniq.api.audit.adapters.out.persistence.AuditLogJpaEntity;
import com.moniq.api.audit.adapters.out.persistence.AuditLogJpaRepository;
import com.moniq.api.catalog.adapters.out.persistence.ProductJpaEntity;
import com.moniq.api.catalog.adapters.out.persistence.ProductJpaRepository;
import com.moniq.api.catalog.adapters.out.persistence.ProductVariantJpaEntity;
import com.moniq.api.catalog.adapters.out.persistence.ProductVariantJpaRepository;
import com.moniq.api.customers.adapters.out.persistence.CustomerJpaEntity;
import com.moniq.api.customers.adapters.out.persistence.CustomerJpaRepository;
import com.moniq.api.dashboard.adapters.out.persistence.AlertJpaRepository;
import com.moniq.api.identity.adapters.out.persistence.UserJpaEntity;
import com.moniq.api.identity.adapters.out.persistence.UserJpaRepository;
import com.moniq.api.inventory.adapters.out.persistence.InventoryMovementJpaEntity;
import com.moniq.api.inventory.adapters.out.persistence.InventoryMovementJpaRepository;
import com.moniq.api.paymentreview.adapters.out.persistence.PaymentReviewJpaEntity;
import com.moniq.api.paymentreview.adapters.out.persistence.PaymentReviewJpaRepository;
import com.moniq.api.sales.adapters.out.persistence.SaleItemJpaEntity;
import com.moniq.api.sales.adapters.out.persistence.SaleItemJpaRepository;
import com.moniq.api.sales.adapters.out.persistence.SaleJpaEntity;
import com.moniq.api.sales.adapters.out.persistence.SaleJpaRepository;
import com.moniq.api.workspace.adapters.out.persistence.WorkspaceJpaEntity;
import com.moniq.api.workspace.adapters.out.persistence.WorkspaceJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MoniqApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WorkspaceJpaRepository workspaceJpaRepository;

    @Autowired
    private UserJpaRepository userJpaRepository;

    @Autowired
    private ProductJpaRepository productJpaRepository;

    @Autowired
    private ProductVariantJpaRepository productVariantJpaRepository;

    @Autowired
    private CustomerJpaRepository customerJpaRepository;

    @Autowired
    private SaleJpaRepository saleJpaRepository;

    @Autowired
    private SaleItemJpaRepository saleItemJpaRepository;

    @Autowired
    private PaymentReviewJpaRepository paymentReviewJpaRepository;

    @Autowired
    private InventoryMovementJpaRepository inventoryMovementJpaRepository;

    @Autowired
    private AuditLogJpaRepository auditLogJpaRepository;

    @Autowired
    private AlertJpaRepository alertJpaRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        saleItemJpaRepository.deleteAll();
        paymentReviewJpaRepository.deleteAll();
        inventoryMovementJpaRepository.deleteAll();
        auditLogJpaRepository.deleteAll();
        alertJpaRepository.deleteAll();
        saleJpaRepository.deleteAll();
        customerJpaRepository.deleteAll();
        productVariantJpaRepository.deleteAll();
        productJpaRepository.deleteAll();
        userJpaRepository.deleteAll();
        workspaceJpaRepository.deleteAll();
    }

    @Test
    void approvePaymentShouldUpdateSaleDeductInventoryAndWriteAuditTrail() throws Exception {
        WorkspaceJpaEntity workspace = createWorkspace(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), "Workspace A");
        UserJpaEntity owner = createUser(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaa01"), workspace.getId(), "owner@a.test", "owner-pass", "owner");
        ProductJpaEntity product = createProduct(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaa02"), workspace.getId(), "PROD-1");
        ProductVariantJpaEntity variant = createVariant(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaa03"), workspace.getId(), product.getId(), "SKU-1", 10);
        CustomerJpaEntity customer = createCustomer(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaa04"), workspace.getId(), "+50250000001");
        SaleJpaEntity sale = createSale(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaa05"), workspace.getId(), customer.getId(), owner.getId(), new BigDecimal("200.00"));
        createSaleItem(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaa06"), workspace.getId(), sale.getId(), variant.getId(), 2, new BigDecimal("100.00"));
        createPaymentReview(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaa07"), workspace.getId(), sale.getId(), new BigDecimal("200.00"));

        mockMvc.perform(post("/sales/{saleId}/approve-payment", sale.getId())
                        .with(httpBasic(owner.getEmail(), "owner-pass")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reviewStatus").value("approved"))
                .andExpect(jsonPath("$.data.reviewedBy").value(owner.getId().toString()));

        SaleJpaEntity persistedSale = saleJpaRepository.findById(sale.getId()).orElseThrow();
        PaymentReviewJpaEntity persistedReview = paymentReviewJpaRepository.findByWorkspaceIdAndSaleId(workspace.getId(), sale.getId()).orElseThrow();
        ProductVariantJpaEntity persistedVariant = productVariantJpaRepository.findById(variant.getId()).orElseThrow();
        List<InventoryMovementJpaEntity> movements = inventoryMovementJpaRepository.findByWorkspaceIdAndVariantId(workspace.getId(), variant.getId());
        List<AuditLogJpaEntity> auditLogs = auditLogJpaRepository.findAll();

        assertThat(persistedSale.getStatus()).isEqualTo("paid");
        assertThat(persistedSale.getApprovedAt()).isNotNull();
        assertThat(persistedReview.getReviewStatus()).isEqualTo("approved");
        assertThat(persistedReview.getReviewedBy()).isEqualTo(owner.getId());
        assertThat(persistedVariant.getStockOnHand()).isEqualTo(8);
        assertThat(movements).hasSize(1);
        assertThat(movements.getFirst().getMovementType()).isEqualTo("sale_approved");
        assertThat(movements.getFirst().getQuantity()).isEqualTo(-2);
        assertThat(auditLogs).anySatisfy(log -> {
            assertThat(log.getAction()).isEqualTo("payment_approved");
            assertThat(log.getEntityId()).isEqualTo(sale.getId());
        });
    }

    @Test
    void approvePaymentShouldRollbackWhenStockWouldGoNegative() throws Exception {
        WorkspaceJpaEntity workspace = createWorkspace(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), "Workspace B");
        UserJpaEntity owner = createUser(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01"), workspace.getId(), "owner@b.test", "owner-pass", "owner");
        ProductJpaEntity product = createProduct(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb02"), workspace.getId(), "PROD-2");
        ProductVariantJpaEntity variant = createVariant(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb03"), workspace.getId(), product.getId(), "SKU-2", 1);
        CustomerJpaEntity customer = createCustomer(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb04"), workspace.getId(), "+50250000002");
        SaleJpaEntity sale = createSale(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb05"), workspace.getId(), customer.getId(), owner.getId(), new BigDecimal("200.00"));
        createSaleItem(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb06"), workspace.getId(), sale.getId(), variant.getId(), 2, new BigDecimal("100.00"));
        createPaymentReview(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb07"), workspace.getId(), sale.getId(), new BigDecimal("200.00"));

        mockMvc.perform(post("/sales/{saleId}/approve-payment", sale.getId())
                        .with(httpBasic(owner.getEmail(), "owner-pass")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("CONFLICT"));

        SaleJpaEntity persistedSale = saleJpaRepository.findById(sale.getId()).orElseThrow();
        PaymentReviewJpaEntity persistedReview = paymentReviewJpaRepository.findByWorkspaceIdAndSaleId(workspace.getId(), sale.getId()).orElseThrow();
        ProductVariantJpaEntity persistedVariant = productVariantJpaRepository.findById(variant.getId()).orElseThrow();

        assertThat(persistedSale.getStatus()).isEqualTo("pending");
        assertThat(persistedSale.getApprovedAt()).isNull();
        assertThat(persistedReview.getReviewStatus()).isEqualTo("pending_review");
        assertThat(persistedReview.getReviewedBy()).isNull();
        assertThat(persistedVariant.getStockOnHand()).isEqualTo(1);
        assertThat(inventoryMovementJpaRepository.findByWorkspaceIdAndVariantId(workspace.getId(), variant.getId())).isEmpty();
        assertThat(auditLogJpaRepository.findAll()).isEmpty();
    }

    @Test
    void adminShouldBeAbleToApprovePaymentButNotReadAuditLogEndpoint() throws Exception {
        WorkspaceJpaEntity workspace = createWorkspace(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc"), "Workspace C");
        createUser(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc01"), workspace.getId(), "owner@c.test", "owner-pass", "owner");
        UserJpaEntity admin = createUser(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc02"), workspace.getId(), "admin@c.test", "admin-pass", "admin");
        ProductJpaEntity product = createProduct(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc03"), workspace.getId(), "PROD-3");
        ProductVariantJpaEntity variant = createVariant(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc04"), workspace.getId(), product.getId(), "SKU-3", 6);
        CustomerJpaEntity customer = createCustomer(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc05"), workspace.getId(), "+50250000003");
        SaleJpaEntity sale = createSale(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc06"), workspace.getId(), customer.getId(), admin.getId(), new BigDecimal("150.00"));
        createSaleItem(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc07"), workspace.getId(), sale.getId(), variant.getId(), 1, new BigDecimal("150.00"));
        createPaymentReview(UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccc08"), workspace.getId(), sale.getId(), new BigDecimal("150.00"));

        mockMvc.perform(post("/sales/{saleId}/approve-payment", sale.getId())
                        .with(httpBasic(admin.getEmail(), "admin-pass")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reviewedBy").value(admin.getId().toString()));

        mockMvc.perform(get("/audit/logs")
                        .with(httpBasic(admin.getEmail(), "admin-pass")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
    }

    @Test
    void workspaceIsolationShouldPreventAccessToForeignSale() throws Exception {
        WorkspaceJpaEntity workspaceA = createWorkspace(UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd"), "Workspace D");
        UserJpaEntity ownerA = createUser(UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddd01"), workspaceA.getId(), "owner@d.test", "owner-pass", "owner");

        WorkspaceJpaEntity workspaceB = createWorkspace(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee"), "Workspace E");
        UserJpaEntity ownerB = createUser(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeee01"), workspaceB.getId(), "owner@e.test", "owner-pass", "owner");
        ProductJpaEntity productB = createProduct(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeee02"), workspaceB.getId(), "PROD-4");
        ProductVariantJpaEntity variantB = createVariant(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeee03"), workspaceB.getId(), productB.getId(), "SKU-4", 5);
        CustomerJpaEntity customerB = createCustomer(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeee04"), workspaceB.getId(), "+50250000004");
        SaleJpaEntity saleB = createSale(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeee05"), workspaceB.getId(), customerB.getId(), ownerB.getId(), new BigDecimal("75.00"));
        createSaleItem(UUID.fromString("eeeeeeee-eeee-eeee-eeee-eeeeeeeeee06"), workspaceB.getId(), saleB.getId(), variantB.getId(), 1, new BigDecimal("75.00"));

        mockMvc.perform(get("/sales/{saleId}", saleB.getId())
                        .with(httpBasic(ownerA.getEmail(), "owner-pass")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    private WorkspaceJpaEntity createWorkspace(UUID id, String name) {
        WorkspaceJpaEntity workspace = new WorkspaceJpaEntity();
        workspace.setId(id);
        workspace.setName(name);
        workspace.setCategory("variedades");
        workspace.setTimezone("America/Guatemala");
        workspace.setCurrency("GTQ");
        workspace.setLocale("es-GT");
        workspace.setCreatedAt(Instant.now());
        workspace.setUpdatedAt(Instant.now());
        return workspaceJpaRepository.save(workspace);
    }

    private UserJpaEntity createUser(UUID id, UUID workspaceId, String email, String rawPassword, String role) {
        UserJpaEntity user = new UserJpaEntity();
        user.setId(id);
        user.setWorkspaceId(workspaceId);
        user.setFullName(role + " user");
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setActive(true);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
        return userJpaRepository.save(user);
    }

    private ProductJpaEntity createProduct(UUID id, UUID workspaceId, String baseSku) {
        ProductJpaEntity product = new ProductJpaEntity();
        product.setId(id);
        product.setWorkspaceId(workspaceId);
        product.setName("Test Product " + baseSku);
        product.setDescription("Test");
        product.setBaseSku(baseSku);
        product.setCategory("ropa");
        product.setActive(true);
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());
        return productJpaRepository.save(product);
    }

    private ProductVariantJpaEntity createVariant(UUID id, UUID workspaceId, UUID productId, String sku, int stockOnHand) {
        ProductVariantJpaEntity variant = new ProductVariantJpaEntity();
        variant.setId(id);
        variant.setWorkspaceId(workspaceId);
        variant.setProductId(productId);
        variant.setSku(sku);
        variant.setAttributeSnapshot("{\"size\":\"M\",\"color\":\"black\"}");
        variant.setPrice(new BigDecimal("100.00"));
        variant.setCost(new BigDecimal("60.00"));
        variant.setStockOnHand(stockOnHand);
        variant.setActive(true);
        variant.setCreatedAt(Instant.now());
        variant.setUpdatedAt(Instant.now());
        return productVariantJpaRepository.save(variant);
    }

    private CustomerJpaEntity createCustomer(UUID id, UUID workspaceId, String phone) {
        CustomerJpaEntity customer = new CustomerJpaEntity();
        customer.setId(id);
        customer.setWorkspaceId(workspaceId);
        customer.setFullName("Customer " + phone);
        customer.setEmail("customer-" + phone + "@test.local");
        customer.setPhone(phone);
        customer.setAddress("Guatemala");
        customer.setNotes("Test");
        customer.setCreatedAt(Instant.now());
        customer.setUpdatedAt(Instant.now());
        return customerJpaRepository.save(customer);
    }

    private SaleJpaEntity createSale(UUID id, UUID workspaceId, UUID customerId, UUID createdBy, BigDecimal total) {
        SaleJpaEntity sale = new SaleJpaEntity();
        sale.setId(id);
        sale.setWorkspaceId(workspaceId);
        sale.setCustomerId(customerId);
        sale.setStatus("pending");
        sale.setOrigin("admin");
        sale.setSubtotal(total);
        sale.setTotal(total);
        sale.setCurrency("GTQ");
        sale.setCreatedBy(createdBy);
        sale.setCreatedAt(Instant.now());
        sale.setUpdatedAt(Instant.now());
        return saleJpaRepository.save(sale);
    }

    private SaleItemJpaEntity createSaleItem(UUID id, UUID workspaceId, UUID saleId, UUID variantId, int quantity, BigDecimal unitPrice) {
        SaleItemJpaEntity saleItem = new SaleItemJpaEntity();
        saleItem.setId(id);
        saleItem.setWorkspaceId(workspaceId);
        saleItem.setSaleId(saleId);
        saleItem.setVariantId(variantId);
        saleItem.setQuantity(quantity);
        saleItem.setUnitPrice(unitPrice);
        saleItem.setLineTotal(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        saleItem.setCreatedAt(Instant.now());
        return saleItemJpaRepository.save(saleItem);
    }

    private PaymentReviewJpaEntity createPaymentReview(UUID id, UUID workspaceId, UUID saleId, BigDecimal amount) {
        PaymentReviewJpaEntity paymentReview = new PaymentReviewJpaEntity();
        paymentReview.setId(id);
        paymentReview.setWorkspaceId(workspaceId);
        paymentReview.setSaleId(saleId);
        paymentReview.setPaymentMethod("cash");
        paymentReview.setSubmittedAmount(amount);
        paymentReview.setSubmittedDate(LocalDate.now());
        paymentReview.setReviewStatus("pending_review");
        paymentReview.setReviewNotes("Awaiting validation");
        paymentReview.setCreatedAt(Instant.now());
        paymentReview.setUpdatedAt(Instant.now());
        return paymentReviewJpaRepository.save(paymentReview);
    }
}
