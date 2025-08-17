import io.restassured.RestAssured;
import io.restassured.filter.session.SessionFilter;
import io.restassured.response.Response;
import org.testng.annotations.Test;

public class RestAssuredTest {

    int candidateId;
    SessionFilter sessionFilter = login(); // store session for reuse

    public static SessionFilter login() {
        SessionFilter sessionFilter = new SessionFilter();

        Response response = RestAssured
                .given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("username", "Admin")
                .formParam("password", "admin123")
                .filter(sessionFilter)
                .post("https://opensource-demo.orangehrmlive.com/index.php/auth/validate"); // correct login endpoint

        int statusCode = response.getStatusCode();
        if (statusCode != 302 && statusCode != 200) {
            throw new RuntimeException("Login failed. Expected 302 or 200 but got " + statusCode);
        }

        return sessionFilter;
    }


    @Test
    public void addCandidateTest() {
        String candidatePayload = """
                {
                    "firstName": "Michael",
                    "lastName": "George",
                    "email": "michaelgeorge2472001@gmail.com",
                    "contactNumber": "01221058768",
                    "resume": "Sample resume text"
                }
                """;

        Response response = RestAssured
                .given()
                .filter(sessionFilter) // pass session here
                .baseUri("https://opensource-demo.orangehrmlive.com")
                .basePath("/web/index.php/api/v2/recruitment/candidates")
                .contentType("application/json")
                .body(candidatePayload)
                .post();

        response.then().statusCode(201);
        candidateId = response.jsonPath().getInt("data.id");
        System.out.println("Candidate ID: " + candidateId);
    }

    @Test(dependsOnMethods = "addCandidateTest")
    public void deleteCandidateTest() {
        Response response = RestAssured
                .given()
                .filter(sessionFilter) // pass session here too
                .baseUri("https://opensource-demo.orangehrmlive.com")
                .basePath("/web/index.php/api/v2/recruitment/candidates/" + candidateId)
                .delete();

        response.then().statusCode(200);
        System.out.println("Deleted Candidate ID: " + candidateId);
    }
}

