package com.example.invoicesystem.repository;

import com.example.invoicesystem.domain.Invoice;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryInvoiceRepository implements InvoiceRepository {

    private final Map<String, Invoice> storage = new ConcurrentHashMap<>();

    @Override
    public Invoice save(Invoice invoice) {
        storage.put(invoice.getId(), invoice);
        return invoice;
    }

    @Override
    public Optional<Invoice> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Invoice> findAll() {
        return new ArrayList<>(storage.values());
    }
}
