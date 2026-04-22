package Common;

import java.io.File;
import java.io.IOException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public interface IBLLFacade extends Remote{
	public String importTextFile(File file) throws IOException, RemoteException;
	public String saveImportedFileToDatabase(String content, String fileName) throws NoSuchAlgorithmException,RemoteException;
	public List<String> getFileSuggestions(String searchTerm)throws RemoteException;
	public String getFileContent(String fileName)throws RemoteException;
	public List<String[]> listFiles()throws RemoteException;
	public boolean saveContentWithPagination(int textFileId, String content)throws RemoteException; 
	public String[] getFileIdByName(String fileName)throws RemoteException; 
	public String transliterateAndStore(String content)throws RemoteException;
	public String lemmatizeWord(String word)throws RemoteException;
	public List<String> extractPOS(String text)throws RemoteException;
    public List<String> stemWords(String text)throws RemoteException;
	public String createFile(String fileName, String text)throws RemoteException;
	public String deleteFile(String fileName)throws RemoteException;
}
