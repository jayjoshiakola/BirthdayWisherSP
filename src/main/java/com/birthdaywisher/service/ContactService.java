package com.birthdaywisher.service;

import com.birthdaywisher.model.Contact;
import com.birthdaywisher.model.User;
import com.birthdaywisher.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ContactService {
    @Autowired
    private ContactRepository contactRepository;

    public Contact save(Contact contact) {
        return contactRepository.save(contact);
    }

    @Transactional(readOnly = true)
    public List<Contact> findByUser(User user) {
        return contactRepository.findByUser(user);
    }

    public void delete(Long id) {
        contactRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Contact> findById(Long id) {
        return contactRepository.findById(id);
    }
}
