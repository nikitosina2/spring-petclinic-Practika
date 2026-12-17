package org.springframework.samples.petclinic.owner;

import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Печатная карточка посещения.
 */
@Controller
class VisitPrintController {

	private final OwnerRepository owners;

	VisitPrintController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GetMapping("/owners/{ownerId}/pets/{petId}/visits/{visitId}/print")
	public String printVisit(@PathVariable("ownerId") Integer ownerId, @PathVariable("petId") Integer petId,
			@PathVariable("visitId") Integer visitId, Map<String, Object> model) {

		Owner owner = this.owners.findById(ownerId).get();
		Pet pet = owner.getPet(petId);

		Visit found = null;
		for (Pet p : owner.getPets()) {
			for (Visit v : p.getVisits()) {
				if (Objects.equals(v.getId(), visitId)) {
					found = v;
				}
			}
		}

		if (found == null) {
			model.put("error", "Посещение не найдено");
			return "visits/visitPrint";
		}

		model.put("owner", owner);
		model.put("pet", pet);
		model.put("visit", found);
		return "visits/visitPrint";
	}

}
