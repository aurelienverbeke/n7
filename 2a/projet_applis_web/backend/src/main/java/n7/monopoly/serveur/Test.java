package n7.monopoly.serveur;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class Test {

    @GetMapping("/test")
    public ResponseEntity<String> connexion() {
        return ResponseEntity.ok("ok");
    }
}