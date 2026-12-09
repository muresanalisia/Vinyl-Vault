package utils;

import parser.ParserException;
import parser.XmlJsonParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class MyFileHandler
{
  
  // Saves to a temporary file first and only then replaces the real file, so a crash while saving
  // cannot leave a half-written file behind.
  public static void writeToJson(String fileName, Object obj) throws IOException
  {
    XmlJsonParser parser = new XmlJsonParser();
    String tempName = fileName + ".tmp"; // make a temporary file to have a copy in case it crashes or something

    try
    {
      parser.toJsonFile(obj, tempName);
    }
    catch (ParserException e)
    {
      throw new IOException("Could not save " + fileName + ": " + e.getMessage(), e);
    }

    Files.move(Paths.get(tempName), Paths.get(fileName), StandardCopyOption.REPLACE_EXISTING);
  }

// i made it generic so i don't need to write it for each class. ask me if you don't know how it works, i'll explain (alisia)
  public static <Item> Item readFromJson(String fileName, Class<Item> type) throws IOException
  {
    XmlJsonParser parser = new XmlJsonParser();

    try
    {
      return parser.fromJsonFile(fileName, type);
    }
    catch (ParserException e)
    {
      throw new IOException("Invalid JSON in " + fileName + ": " + e.getMessage(), e);
    }
  }
}
