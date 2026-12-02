package com.library.library_management_system.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.library.library_management_system.model.LibrarianLoginUnlock;
import com.library.library_management_system.repository.LibrarianLoginUnlockRepository;

import jakarta.transaction.Transactional;

@Service
public class LibrarianLoginUnlockService {

    private final LibrarianLoginUnlockRepository unlockRepository;

    public LibrarianLoginUnlockService(
            LibrarianLoginUnlockRepository unlockRepository) {
        this.unlockRepository = unlockRepository;
    }
// the method grants a login unlock to a Librarian.
    @Transactional
    public LibrarianLoginUnlock grantUnlock(String librarianId){
        // stores that Id which I have to unlock based on status i,e Active in Repository
        Optional<LibrarianLoginUnlock> existingUnlock = unlockRepository.findFirstByLibrarianIdAndStatusOrderByCreatedAtDesc(librarianId, "ACTIVE");

        // Check whether a record or Optional was found or Empty
        if(existingUnlock.isPresent()){
            LibrarianLoginUnlock record = existingUnlock.get();
            if(record.getExpiresAt().isAfter(LocalDateTime.now())){
                throw new RuntimeException("An Active login unlock already Exists for this librarian");
            }

            record.setStatus("EXPIRED");
            unlockRepository.save(record);
        }

        LibrarianLoginUnlock unlock = new LibrarianLoginUnlock();
        unlock.setLibrarianId(librarianId);
        unlock.setExpiresAt(LocalDateTime.now().plusMinutes(15));

        return unlockRepository.save(unlock);
    }

    @Transactional
// Optional<LibrarianLoginUnlock> — the method may return an unlock record, or it may return nothing.
    public Optional<LibrarianLoginUnlock> consumeValidUnlock(String librarianId){
        // stores that Id which I have to unlock based on status i,e Active in Repository
        Optional<LibrarianLoginUnlock> unlock = unlockRepository.findFirstByLibrarianIdAndStatusOrderByCreatedAtDesc(librarianId, "ACTIVE");

        // Check whether a record or Optional was found or Empty
        if(unlock.isEmpty()){
            return Optional.empty();
        }

// unlock.get() — extract the actual record from the Optional
    // Get the actual unlock record
        LibrarianLoginUnlock record = unlock.get();

    // Check whether the unlock has expired
        // get the Expiration time that stored and also check the time is earlier than another
        if( !record.getExpiresAt().isAfter(LocalDateTime.now()) ) {

            // mark the status as Expired once timed out
            record.setStatus("EXPIRED");
            // save to repository or database
            unlockRepository.save(record);
            return Optional.empty();
        }
// It helps to give permission one time only mean having time but once password changed then access direct login access revoke from the ID
        // ACTIVE → USED: prevents it from being treated as an active unlock again
        record.setStatus("USED");
        record.setUsedAt(LocalDateTime.now());
        unlockRepository.save(record);

        return Optional.of(record);
    }
}