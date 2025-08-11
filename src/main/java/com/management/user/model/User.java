package com.management.user.model;

import java.sql.Timestamp;

import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "users", schema = "user_management")
@Data
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "user_id")
	private Long userId;
	
	@Column(name = "full_name")	
	private String fullName;
	
	private String email;
	private String phone;
	@Column(name = "password_hash")
	private String passwordHash;
	private String role = "customer";
	private Boolean isVerified = false;
	private Boolean isActive = true;
	private Timestamp lastLogin;
	
	@Autowired
	
	
	@ManyToOne(cascade = CascadeType.PERSIST)
	@JoinColumn(name = "partner_id", referencedColumnName = "partnerId", foreignKey = @ForeignKey(name = "fk_partner_user"))
	private TheatrePartner partner;
}
