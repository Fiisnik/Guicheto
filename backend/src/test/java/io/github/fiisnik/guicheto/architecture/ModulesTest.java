package io.github.fiisnik.guicheto.architecture;

import io.github.fiisnik.guicheto.GuichetoApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModulesTest {

    @Test
    void les_modules_respectent_leurs_frontieres() {
        ApplicationModules.of(GuichetoApplication.class).verify();
    }
}
