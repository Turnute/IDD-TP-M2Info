package DAOTests;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        DAOFactoryTest.class,
        ExemplaireDAOTest.class,
        LivreDAOTest.class,
        PersonneDAOTest.class
})

public class AllDAOTests {

}
