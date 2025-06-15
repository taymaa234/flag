package com.ecommerce1.flag.Repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce1.flag.Model.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

}
