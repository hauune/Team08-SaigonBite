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
public class MenuItemManagementService extends ApplicationSupport {
  public MenuItemManagementService(Store db, ObjectMapper json) {
    super(db, json);
  }

  public void item(
      String user,
      long id,
      long version,
      long brand,
      String name,
      String description,
      long price,
      List<Long> hubs,
      String command,
      String key) {
    action(
        user,
        key,
        "ITEM|"
            + id
            + "|"
            + version
            + "|"
            + brand
            + "|"
            + name
            + "|"
            + description
            + "|"
            + price
            + "|"
            + hubs
            + "|"
            + command,
        "ADMIN",
        c -> {
          if (command.equals("ARCHIVE")) {
            require(
                repositories.menuItemRepository.writeItem(c, id, version) == 1,
                "Item changed or archived.");
            return "archived";
          }
          require(
              name != null
                  && !name.isBlank()
                  && description != null
                  && !description.isBlank()
                  && price > 0,
              "Name, description and positive price required.");
          require(
              !repositories.brandRepository.findItem(c, brand).isEmpty(), "Active brand required.");
          for (long h : hubs)
            require(!repositories.hubRepository.findItem(c, h).isEmpty(), "Choose active hubs.");
          long target = id;
          if (id == 0) {
            require(!hubs.isEmpty(), "Choose at least one active hub.");
            target =
                repositories.menuItemRepository.createItem(
                    c,
                    brand,
                    name.trim(),
                    name.trim().toLowerCase(Locale.ROOT),
                    description,
                    price);
          } else {
            require(
                repositories.menuItemRepository.writeItem2(
                        c,
                        name.trim(),
                        name.trim().toLowerCase(Locale.ROOT),
                        description,
                        price,
                        id,
                        brand,
                        version)
                    == 1,
                "Item changed, archived, or brand reassignment attempted.");
            repositories.hubOfferingRepository.writeItem(c, id);
          }
          for (long h : hubs) repositories.hubOfferingRepository.writeItem2(c, target, h);
          return "saved";
        });
  }
}
