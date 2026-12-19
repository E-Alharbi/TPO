package Optimizer.Util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Txt {

	public synchronized void WriteTxtFile(String FileName, String Txt) throws IOException {

		File yourFile = new File(FileName);
		yourFile.createNewFile();
		BufferedWriter output;
		output = new BufferedWriter(new FileWriter(FileName, true));
		output.append(Txt);

		output.close();
	}

	public String readFileAsString(String filePath) throws IOException {
		StringBuffer fileData = new StringBuffer();
		//BufferedReader reader = new BufferedReader(new FileReader(filePath));
		BufferedReader reader = new BufferedReader( new InputStreamReader( new FileInputStream( filePath ), "UTF-8" ) );

		char[] buf = new char[1024];
		int numRead = 0;
		while ((numRead = reader.read(buf)) != -1) {
			String readData = String.valueOf(buf, 0, numRead);
			fileData.append(readData);
		}
		reader.close();
		return fileData.toString();
	}
}
