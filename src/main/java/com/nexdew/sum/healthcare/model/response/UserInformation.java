package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Roles;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserInformation implements UserDetails {
	 /**
	 * 
	 */
	 private static final long serialVersionUID = 1L;

	 private List<Roles> roles;
	 private String mobileNumber;
	 private String password;
	 
	 
	 
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {

		ArrayList<GrantedAuthority> set=new ArrayList<>();
		this.roles.forEach(role->{
			GrantedAuthority authority = new SimpleGrantedAuthority(role.getName());
			set.add(authority);
		});
		return set ;
	}
	
	

	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
   	return mobileNumber;
	}

	@Override
	public boolean isAccountNonExpired() {

		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {

		return true;
	}

}
