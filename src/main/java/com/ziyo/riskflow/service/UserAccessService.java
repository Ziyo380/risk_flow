package com.ziyo.riskflow.service;

import com.ziyo.riskflow.entity.Report;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.entity.User;
import com.ziyo.riskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserAccessService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException("Authentication is required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException("User session is invalid"));
    }

    @Transactional(readOnly = true)
    public User requireCurrentUser(Long userId) {
        User currentUser = getCurrentUser();

        if (!Objects.equals(currentUser.getId(), userId)) {
            throw new AccessDeniedException("Cannot access another user workspace");
        }

        return currentUser;
    }

    @Transactional(readOnly = true)
    public void requireAccountOwner(TradingAccount account) {
        User currentUser = getCurrentUser();

        if (!Objects.equals(account.getUser().getId(), currentUser.getId())) {
            throw new AccessDeniedException("Cannot access another user's account");
        }
    }

    @Transactional(readOnly = true)
    public void requireReportOwner(Report report) {
        User currentUser = getCurrentUser();

        if (!Objects.equals(report.getUser().getId(), currentUser.getId())) {
            throw new AccessDeniedException("Cannot access another user's report");
        }
    }
}
