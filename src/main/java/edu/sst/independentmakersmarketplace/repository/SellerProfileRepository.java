package edu.sst.independentmakersmarketplace.repository;
import edu.sst.independentmakersmarketplace.entity.SellerProfile; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.util.*;
public interface SellerProfileRepository extends JpaRepository<SellerProfile,Long> { Optional<SellerProfile> findByContactEmailIgnoreCase(String email); @Query("select distinct s from SellerProfile s join s.categories t where lower(t)=lower(:tag)") List<SellerProfile> findDistinctByTag(@Param("tag") String tag); }
