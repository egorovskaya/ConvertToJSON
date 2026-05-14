import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.opencsv.CSVReader;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws ParserConfigurationException, IOException, SAXException {
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};

        String fileName = "data.csv";

        List<Employee> list = parseCSV(columnMapping, fileName);

        String json = listToJson(list);

        writeString(json, "data.json");

        //Convert from xml to json
        List<Employee> listXML = parseXML("data.xml");

        String fromListToJson = listToJson(listXML);

        writeString(fromListToJson, "data2.json");
    }


    private static List<Employee> parseCSV(String[] columnMapping, String fileName) {
        List<Employee> staff = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(fileName))) {
            ColumnPositionMappingStrategy<Employee> strategy = new ColumnPositionMappingStrategy<>();
            strategy.setType(Employee.class);
            strategy.setColumnMapping(columnMapping);
            CsvToBean<Employee> csv = new CsvToBeanBuilder<Employee>(reader)
                    .withMappingStrategy(strategy)
                    .build();
            staff = csv.parse();
        } catch (Exception e) {
            e.getMessage();
        }
        return staff;
    }

    private static String listToJson(List<Employee> list) {
        GsonBuilder builder = new GsonBuilder();
        builder.setPrettyPrinting();
        Gson gson = builder.create();

        //Type listType = new TypeToken<List<T>>() {}.getType();
        String json = gson.toJson(list);
        return json;
    }

    public static void writeString(String json, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(json);
            writer.flush();
        } catch (Exception e) {
            e.getMessage();
        }
    }

    private static List<Employee> parseXML(String fileName) throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new File(fileName));

        Node root = doc.getDocumentElement();

        NodeList nodeList = root.getChildNodes();

        List<Employee> staff = new ArrayList<>();

        NodeList employeeList = doc.getElementsByTagName("employee");

        for (int i = 0; i < employeeList.getLength(); i++) {
            Node node = employeeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element element1 = (Element) node;
                NodeList nodeList1 = element1.getElementsByTagName("id");
                Element elementId = (Element) nodeList1.item(0);
                NodeList nodeId = elementId.getChildNodes();
                String ID = nodeId.item(0).getNodeValue();

                NodeList nodeList2 = element1.getElementsByTagName("firstName");
                Element elementFirstName = (Element) nodeList2.item(0);
                NodeList nodeFirstName = elementFirstName.getChildNodes();
                String FirstName = nodeFirstName.item(0).getNodeValue();

                NodeList nodeList3 = element1.getElementsByTagName("lastName");
                Element elementLastName = (Element) nodeList3.item(0);
                NodeList nodeLastName = elementLastName.getChildNodes();
                String LastName = nodeLastName.item(0).getNodeValue();

                NodeList nodeList4 = element1.getElementsByTagName("country");
                Element elementCountry = (Element) nodeList4.item(0);
                NodeList nodeCountry = elementCountry.getChildNodes();
                String Country = nodeCountry.item(0).getNodeValue();

                NodeList nodeList5 = element1.getElementsByTagName("age");
                Element elementAge = (Element) nodeList5.item(0);
                NodeList nodeAge = elementAge.getChildNodes();
                String Age = nodeAge.item(0).getNodeValue();

                Employee employee = new Employee(Long.parseLong(ID), FirstName, LastName, Country, Integer.parseInt(Age));
                staff.add(employee);
            }
        }
        return staff;

    }
}
