package org.springframework.samples.petclinic.owner;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VisitPrintController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VisitPrintControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	private Owner owner;

	private Pet pet;

	@BeforeEach
	void init() {
		owner = new Owner();
		owner.setId(1);
		owner.setFirstName("Ivan");
		owner.setLastName("Petrov");
		pet = newPet(1, "Barsik");
		given(this.owners.findById(1)).willReturn(Optional.of(owner));
	}

	private Pet newPet(int id, String name) {
		Pet p = new Pet();
		p.setId(id);
		p.setName(name);
		owner.addPet(p);
		return p;
	}

	private void addVisit(Pet target, int id, String description) {
		Visit v = new Visit();
		v.setId(id);
		v.setDate(LocalDate.of(2026, 12, 14));
		v.setDescription(description);
		target.addVisit(v);
	}

	@Test
	void shouldShowVisitCard() throws Exception {
		addVisit(pet, 5, "Плановый осмотр");
		mockMvc.perform(get("/owners/1/pets/1/visits/5/print"))
			.andExpect(status().isOk())
			.andExpect(view().name("visits/visitPrint"))
			.andExpect(model().attributeExists("owner", "pet", "visit"));
	}

	@Test
	void shouldShowMessageWhenVisitNotFound() throws Exception {
		mockMvc.perform(get("/owners/1/pets/1/visits/999/print"))
			.andExpect(model().attribute("error", "Посещение не найдено"));
	}

	@Test
	void shouldFindVisitWithIdAbove127() throws Exception {
		addVisit(pet, 1000, "Граничное значение id");
		mockMvc.perform(get("/owners/1/pets/1/visits/1000/print")).andExpect(model().attributeExists("visit"));
	}

	@Test
	void shouldReturn404WhenOwnerNotFound() throws Exception {
		given(this.owners.findById(42)).willReturn(Optional.empty());
		mockMvc.perform(get("/owners/42/pets/1/visits/5/print")).andExpect(status().isNotFound());
	}

	@Test
	void shouldShowMessageWhenPetNotFound() throws Exception {
		addVisit(pet, 5, "Посещение есть, но питомец из адреса не существует");
		mockMvc.perform(get("/owners/1/pets/77/visits/5/print")).andExpect(model().attributeExists("error"));
	}

	@Test
	void shouldNotShowVisitOfAnotherPet() throws Exception {
		Pet other = newPet(2, "Murka");
		addVisit(other, 8, "Чужой питомец");
		mockMvc.perform(get("/owners/1/pets/1/visits/8/print")).andExpect(model().attributeExists("error"));
	}

	@Test
	void shouldEscapeHtmlInDescription() throws Exception {
		addVisit(pet, 6, "<script>alert(1)</script>");
		mockMvc.perform(get("/owners/1/pets/1/visits/6/print"))
			.andExpect(content().string(not(containsString("<script>alert(1)</script>"))))
			.andExpect(content().string(containsString("&lt;script&gt;")));
	}

}
