package dev.earbook.app

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HomeController {
    @GetMapping("/")
    fun index(model: Model): String {
        model.addAttribute("appName", "earbook")
        model.addAttribute("status", "Scaffolded starter")
        model.addAttribute("modes", listOf("Interactive CLI", "Local web UI", "Dry-run planning"))
        model.addAttribute("pipeline", listOf("Discover", "Inspect", "Plan", "Generate"))
        return "index"
    }
}
