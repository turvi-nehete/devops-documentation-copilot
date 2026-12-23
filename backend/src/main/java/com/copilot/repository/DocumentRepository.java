
package com.copilot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.copilot.entity.Document;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

}
