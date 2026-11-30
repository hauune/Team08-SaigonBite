package vn.edu.tdtu.saigonbite.application;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import vn.edu.tdtu.saigonbite.domain.*;
import vn.edu.tdtu.saigonbite.persistence.Store;

@Service
public class BrandManagementService extends ApplicationSupport {
  public BrandManagementService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public void brand(
      String user,
      long id,
      long version,
      String name,
      String description,
      String command,
      String key) {
    action(
        user,
        key,
        "BRAND|" + id + "|" + version + "|" + name + "|" + description + "|" + command,
        "ADMIN",
        c -> {
          if (command.equals("ARCHIVE")) {
            require(
                repositories.brandRepository.writeBrand(c, id, version) == 1,
                "Brand changed or archived.");
            repositories.menuItemRepository.writeBrand(c, id);
          } else {
            require(name != null && !name.isBlank(), "Brand name is required.");
            if (id == 0)
              repositories.brandRepository.writeBrand2(
                  c, name.trim(), name.trim().toLowerCase(Locale.ROOT), description);
            else
              require(
                  repositories.brandRepository.writeBrand3(
                          c,
                          name.trim(),
                          name.trim().toLowerCase(Locale.ROOT),
                          description,
                          id,
                          version)
                      == 1,
                  "Brand changed or archived.");
          }
          return "saved";
        });
  }
}
