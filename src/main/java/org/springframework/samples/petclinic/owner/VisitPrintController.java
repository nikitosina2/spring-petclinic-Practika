package org.springframework.samples.petclinic.owner;

import java.util.Objects;
import java.util.Optional;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Печатная карточка посещения.
 */
@Controller
class VisitPrintController {

	private static final String VIEW = "visits/visitPrint";

	private final OwnerRepository owners;

	VisitPrintController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GetMapping("/owners/{ownerId}/pets/{petId}/visits/{visitId}/print")
	public String printVisit(@PathVariable("ownerId") Integer ownerId, @PathVariable("petId") Integer petId,
			@PathVariable("visitId") Integer visitId, Model model, HttpServletResponse response) {

		Optional<Owner> optionalOwner = this.owners.findById(ownerId);
		if (optionalOwner.isEmpty()) {
			return notFound(model, response, "Владелец не найден");
		}
		Owner owner = optionalOwner.get();

		Pet pet = owner.getPet(petId);
		if (pet == null) {
			return notFound(model, response, "Питомец не найден");
		}

		Visit visit = null;
		for (Visit v : pet.getVisits()) {
			if (Objects.equals(v.getId(), visitId)) {
				visit = v;
			}
		}
		if (visit == null) {
			return notFound(model, response, "Посещение не найдено");
		}

		model.addAttribute("owner", owner);
		model.addAttribute("pet", pet);
		model.addAttribute("visit", visit);
		return VIEW;
	}

	private String notFound(Model model, HttpServletResponse response, String message) {
		response.setStatus(HttpServletResponse.SC_NOT_FOUND);
		model.addAttribute("error", message);
		return VIEW;
	}

}
