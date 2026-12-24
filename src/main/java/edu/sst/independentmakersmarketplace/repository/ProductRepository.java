package edu.sst.independentmakersmarketplace.repository;
import edu.sst.independentmakersmarketplace.entity.Product; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.util.*;
public interface ProductRepository extends JpaRepository<Product,Long> { @Query("select distinct p from Product p join p.tags t where lower(t)=lower(:tag)") List<Product> findDistinctByTag(@Param("tag") String tag); @Query("select p from Product p where p.owner.id=:ownerId") List<Product> findByOwner_Id(@Param("ownerId") Long ownerId); }
