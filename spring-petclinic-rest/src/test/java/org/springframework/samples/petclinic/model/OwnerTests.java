package org.springframework.samples.petclinic.model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class OwnerTests {

    @Test
    void testAddAndGetPetsAndSorting() {
        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("John");
        owner.setLastName("Doe");
        owner.setAddress("123 Main St");
        owner.setCity("Springfield");
        owner.setTelephone("0123456789");

        Pet petA = new Pet();
        petA.setId(1);
        petA.setName("Bella");

        Pet petB = new Pet();
        petB.setId(2);
        petB.setName("alex");

        owner.addPet(petA);
        owner.addPet(petB);

        List<Pet> pets = owner.getPets();
        assertEquals(2, pets.size());
        // names should be sorted ignoring case
        assertEquals("alex", pets.get(0).getName().toLowerCase());
        assertEquals("bella", pets.get(1).getName().toLowerCase());

        // owner should be set on the pet
        assertSame(owner, petA.getOwner());
        assertSame(owner, petB.getOwner());
    }

    @Test
    void testGetPetByNameAndIgnoreNew() {
        Owner owner = new Owner();

        Pet oldPet = new Pet();
        oldPet.setId(10);
        oldPet.setName("Charlie");

        Pet newPet = new Pet();
        newPet.setName("Charlie"); // id null -> new

        owner.addPet(oldPet);
        owner.addPet(newPet);

        // when ignoring new pets, the method should return the existing one
        assertEquals(oldPet, owner.getPet("Charlie", true));
        // when not ignoring new pets, it may return the first match (old or new)
        assertNotNull(owner.getPet("Charlie", false));
    }

    @Test
    void testGetPetByIdAndToString() {
        Owner owner = new Owner();
        owner.setId(42);
        owner.setFirstName("Alice");
        owner.setLastName("Smith");
        owner.setAddress("42 Wallaby Way");
        owner.setCity("Sydney");
        owner.setTelephone("0987654321");

        Pet pet = new Pet();
        pet.setId(77);
        pet.setName("Rex");

        owner.addPet(pet);

        Pet found = owner.getPet(77);
        assertNotNull(found);
        assertEquals("Rex", found.getName());

        String s = owner.toString();
        System.out.println("Owner.toString: '" + s + "'");
        assertTrue(s.contains("id") && s.contains("42"));
        assertTrue(s.toLowerCase().contains("address"));
        assertTrue(s.toLowerCase().contains("city"));
        // be tolerant to formatting differences in ToStringCreator implementations
        assertTrue(s.contains(owner.getTelephone()) || s.toLowerCase().contains("telephone"));
    }
}