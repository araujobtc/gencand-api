package com.gencand.gencand_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ContextoAplicacaoTest {
    @Test
    void iniciaContextoComMigrationsEValidacaoDoHibernate() {
        // O sucesso do teste confirma que o contexto iniciou, o Flyway migrou
        // o PostgreSQL de CI e o Hibernate validou o schema com ddl-auto=validate.
    }
}
