import parser.ParserException;
import parser.XmlJsonParser;

import java.util.ArrayList;

public class TestData
{
  static void main(String[] args)
  {
    XmlJsonParser x = new XmlJsonParser();

    VinylVault v1 = new VinylVault();

    v1.getAllPersons().addPerson(new Person("A","B@B.B", "12345678"));


    ArrayList<String> a1 = new ArrayList<String>();
    a1.add("Bob");

    ArrayList<String> a2 = new ArrayList<String>();
    a2.add("BobBob");

    v1.getAllRecords().addRecord(new Record("A", a1, 2026, "1", a2, "12121212"));
    v1.getAllGroupings().addGrouping(new Grouping());

    /*try
    {
      x.toJsonFile(v1, "Vinyl-Vault/vinalvault2.json");
    }
    catch (ParserException e)
    {
      throw new RuntimeException(e);
    }
*/
   try
    {
      VinylVault v = x.fromJsonFile("Vinyl-Vault/vinylvault.json", VinylVault.class);
      System.out.println(v.getAllRecords());
    }
    catch (ParserException e)
    {
      System.out.println(e.getMessage());
    }
  }
}
