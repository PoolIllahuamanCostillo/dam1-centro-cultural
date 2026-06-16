package com.fplumara.dam1.cultural.controller;

import com.fplumara.dam1.cultural.dto.ReservaFormDTO;
import com.fplumara.dam1.cultural.exception.ReglaNegocioException;
import com.fplumara.dam1.cultural.model.EstadoReserva;
import com.fplumara.dam1.cultural.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller@RequiredArgsConstructor
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    private void cargarOpciones(Model model) {
        model.addAttribute("actividades", reservaService.listarActividades());
        model.addAttribute("espacios", reservaService.listarEspacioDisponibles());
    }


    @GetMapping
    public String listar(
            @RequestParam(required = false) EstadoReserva estado,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Model model
    ) {
        model.addAttribute("reservas", reservaService.listar(estado, fecha));
        model.addAttribute("estado", estado);
        model.addAttribute("fecha", fecha);
        return "reservas-agenda";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("reserva", reservaService.buscarPorId(id));

        return "reserva-detalle";
    }

    // Mostrar el formulario
    @GetMapping("/nueva")
    public String mostrarFormulario(Model model) {
        //Esto es por el atributo th:object"${reserva}"
        // Crea un objeto vacío
        model.addAttribute("reserva", new ReservaFormDTO());
        // Carga los datos necesarios para los desplegables
        cargarOpciones(model);

        // Envía ese objeto vacío a la vista (HTML)
        // para que el usuario vea un formulario limpio.
        return "reserva-formulario";
    }

    // Procesar el formulario
    @PostMapping
    public String crear(@Valid ReservaFormDTO reserva,
                        BindingResult bindingResult,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        {
            if (bindingResult.hasErrors()) {
                cargarOpciones(model);
                return "reserva-formulario";
            }

            try {
                reservaService.crear(reserva);
                redirectAttributes.addFlashAttribute(
                        "mensaje",
                        "Reserva creada correctamente"
                );
                return "redirect:/reservas";
            } catch (ReglaNegocioException exception) {
                model.addAttribute("errorGeneral", exception.getMessage());
                cargarOpciones(model);
                return "reserva-formulario";
            }
        }
    }


    // Confirmar
    @PostMapping("/{id}/confirmar")
    public String confirmar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        reservaService.confirmar(id);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "Reserva confirmada correctamente"
        );

        return "redirect:/reservas";
    }

    // Cancelar
    @PostMapping("/{id}/cancelar")
    public String cancelar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        reservaService.cancelar(id);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "Reserva cancelada correctamente"
        );

        return "redirect:/reservas";
    }


}

