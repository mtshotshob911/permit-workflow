package za.gov.dedect.workflow.dto.map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import za.gov.gpaa.ldap.service.dto.UserSummaryDto;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class OnBehalfOfAuthentication implements Authentication {

    private final UserSummaryDto userInfo;
    private boolean authenticated;

    public OnBehalfOfAuthentication(UserSummaryDto userInfo) {
        this.userInfo = userInfo;
        setAuthenticated(true);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> roles = new HashSet<>();
        for (String role : userInfo.getGroups()) {
            roles.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
        }
        return roles;
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getDetails() {
        return String.format("%s %s", userInfo.getFirstName(), userInfo.getLastName());
    }

    @Override
    public Object getPrincipal() {
        return null;
    }

    @Override
    public boolean isAuthenticated() {
        return authenticated;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
        this.authenticated = isAuthenticated;
    }

    @Override
    public String getName() {
        return userInfo.getUserName();
    }

    public String getOrganisation() {
        return userInfo.getOrganisation();
    }

    public String getFirstName() {
        return userInfo.getFirstName();
    }

    public String getLastName() {
        return userInfo.getLastName();
    }

    public boolean hasRole(String role) {
        return getAuthorities().contains(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
    }

}
