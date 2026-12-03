package com.example.internship.repository;

import com.example.internship.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository
        extends JpaRepository<CustomerOrder, Long> {

}
