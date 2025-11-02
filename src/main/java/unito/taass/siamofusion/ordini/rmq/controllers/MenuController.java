package unito.taass.siamofusion.ordini.rmq.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import unito.taass.siamofusion.ordini.rmq.dto.DTOMapper;
import unito.taass.siamofusion.ordini.rmq.dto.ElementoMenuDto;
import unito.taass.siamofusion.ordini.rmq.services.MenuService;

import java.util.Arrays;

@RestController
@RequestMapping("/menu")
class MenuController {
    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("")
    ResponseEntity<ElementoMenuDto[]> getMenu() {
        ElementoMenuDto[] list = Arrays.stream(menuService.getAllElementiMenu())
                .map(DTOMapper::toDto).toArray(ElementoMenuDto[]::new);
        return ResponseEntity.ok(list);
    }

    @GetMapping("{id}")
    ResponseEntity<ElementoMenuDto> getMenu(@PathVariable Integer id) {
        ElementoMenuDto elem = DTOMapper.toDto(menuService.getElementoMenu(id));
        return ResponseEntity.ok(elem);
    }

}
