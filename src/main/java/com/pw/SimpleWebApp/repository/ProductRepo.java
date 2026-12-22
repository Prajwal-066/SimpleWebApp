package com.pw.SimpleWebApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pw.SimpleWebApp.model.product;
// import com.pw.SimpleWebApp.services.*;

@Repository
public interface ProductRepo extends JpaRepository<product, Integer> {

}
