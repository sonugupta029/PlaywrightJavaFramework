package tests;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

public class DataProviderDemoTest {

    @DataProvider(name = "basicData") //Multidimensional array of object
    public Object[][] basicData() {
        return new Object[][]{{"user1@mailinator.com", "Qwerty@05"}, {"user2@mailinator.com", "Qwerty@05"}};
    }

    @Test(dataProvider = "basicData")
    public void testFillForm(String email, String password) {
        System.out.println("Basic Data");
        System.out.println(email);
        System.out.println(password);
    }

    @DataProvider(name = "hashmapData")
    public Object[][] hashmapData(){
        HashMap<String, String> user1 = new HashMap<>();
        user1.put("email", "user1@mailinator.com");
        user1.put("password", "Qwerty@05");

        HashMap<String, String> user2 = new HashMap<>();
        user2.put("email", "user2@mailinator.com");
        user2.put("password", "Qwerty@05");

        return new Object[][] {{user1}, {user2}};
    }

    @Test(dataProvider = "hashmapData")
    public void testWithHashMap(HashMap<String, String> hashMapData){
        System.out.println("HashMap Data");

        System.out.println(hashMapData.get("email"));
        System.out.println(hashMapData.get("password"));

    }

    @DataProvider(name = "jsonData")
    public Object[][] jsonData() throws IOException {
        String jsonContent = new String(Files.readAllBytes(Paths.get(System.getProperty("user.dir") + "/src/test/resources/testData_TC1.json")));
        Type type = new TypeToken<List<HashMap<String, String>>>(){}.getType();
        List<HashMap<String,String>> list = new Gson().fromJson(jsonContent, type);
        Object [][] table = new Object[list.size()][1];
        for (int i=0;i< list.size();i++){
            table[i][0] = list.get(i);
        }
        return table;
    }

    @Test(dataProvider = "jsonData")
    public void testWithJson(HashMap<String,String> data){
        System.out.println("Json Data");

        System.out.println(data.get("email"));
        System.out.println(data.get("password"));

    }
}
