package org.jsp.LoginAndRegister.Controller;

import org.jsp.LoginAndRegister.Entity.CategoriaProducto;
import org.jsp.LoginAndRegister.Repository.CategoriaProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/categorias")
public class CategoriaProductoController {

    @Autowired
    private CategoriaProductoRepository categoriaRepository;

    // --- LISTAR ---
    @GetMapping
    public String listarCategorias(Model model) {
        configurarModelo(model, new CategoriaProducto(), false);
        return "categorias";
    }

    // --- GUARDAR ---
    @PostMapping("/guardar")
    public String guardarCategoria(@ModelAttribute CategoriaProducto categoria) {
        categoriaRepository.save(categoria);
        return "redirect:/categorias";
    }

    // --- EDITAR ---
    @GetMapping("/editar/{id}")
    public String editarCategoria(@PathVariable Long id, Model model) {
        Optional<CategoriaProducto> categoria = categoriaRepository.findById(id);
        if (categoria.isPresent()) {
            configurarModelo(model, categoria.get(), false);
            return "categorias";
        }
        return "redirect:/categorias";
    }

    // --- VER ---
    @GetMapping("/ver/{id}")
    public String verCategoria(@PathVariable Long id, Model model) {
        Optional<CategoriaProducto> categoria = categoriaRepository.findById(id);
        if (categoria.isPresent()) {
            configurarModelo(model, categoria.get(), true);
            return "categorias";
        }
        return "redirect:/categorias";
    }

    // --- ELIMINAR ---
    @GetMapping("/eliminar/{id}")
    public String eliminarCategoria(@PathVariable Long id) {
        categoriaRepository.deleteById(id);
        return "redirect:/categorias";
    }

    // --- BUSCAR ---
    @GetMapping("/buscar")
    public String buscarCategorias(@RequestParam String nombre, Model model) {
        List<CategoriaProducto> categorias = categoriaRepository.findAll();
        String query = nombre.toLowerCase();

        List<CategoriaProducto> filtradas = categorias.stream()
                .filter(c -> c.getNombre().toLowerCase().contains(query) ||
                        (c.getDescripcion() != null && c.getDescripcion().toLowerCase().contains(query)))
                .toList();

        model.addAttribute("listaCategorias", filtradas);
        model.addAttribute("categoria", new CategoriaProducto());
        model.addAttribute("readonly", false);
        return "categorias";
    }

    private void configurarModelo(Model model, CategoriaProducto categoria, boolean readonly) {
        model.addAttribute("categoria", categoria);
        model.addAttribute("listaCategorias", categoriaRepository.findAll());
        model.addAttribute("readonly", readonly);
    }
}