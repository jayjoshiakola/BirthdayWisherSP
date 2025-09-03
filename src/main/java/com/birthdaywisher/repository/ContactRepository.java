package com.birthdaywisher.repository;

import com.birthdaywisher.model.Contact;
import com.birthdaywisher.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByUser(User user);
}
