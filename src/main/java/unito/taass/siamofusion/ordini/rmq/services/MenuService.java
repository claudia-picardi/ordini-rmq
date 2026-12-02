package unito.taass.siamofusion.ordini.rmq.services;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import unito.taass.siamofusion.split.infrastructure.exceptions.NotFoundException;
import unito.taass.siamofusion.ordini.rmq.entities.ElementoMenu;
import unito.taass.siamofusion.ordini.rmq.repositories.ElementiMenuRepo;

@Service
public class MenuService {
    ElementiMenuRepo elementiMenuRepo;

    public MenuService(ElementiMenuRepo elementiMenuRepo) {
        this.elementiMenuRepo = elementiMenuRepo;
    }

    @PostConstruct
    private void initElementiMenu() {
        if (elementiMenuRepo.count() > 0) return;
        elementiMenuRepo.save(new ElementoMenu(ElementoMenu.Tipo.bar,
                "Bevande analcoliche",
                "Acqua minerale 1lt",
                2.0));
        elementiMenuRepo.save(new ElementoMenu(ElementoMenu.Tipo.cucina,
                "Antipasti",
                "Involtino primavera alla parmigiana (2pz)",
                10.0));
        elementiMenuRepo.save(new ElementoMenu(ElementoMenu.Tipo.cucina,
                "Piatti principali",
                "Ramen di Nonna Pina",
                14.0));
        elementiMenuRepo.save(new ElementoMenu(ElementoMenu.Tipo.cucina,
                "Piatti principali",
                "Wan Ton di borragine in brodo di miso spicy",
                14.0));
    }

    public ElementoMenu getElementoMenu(int id) {
        return elementiMenuRepo.findById(id).
                orElseThrow(() -> new NotFoundException("Elemento menu " + id + " non trovato"));
    }

    public ElementoMenu[] getAllElementiMenu() {
        return elementiMenuRepo.findAll().toArray(new ElementoMenu[0]);
    }
}
