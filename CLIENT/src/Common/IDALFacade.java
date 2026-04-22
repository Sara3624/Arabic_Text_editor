package Common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public interface IDALFacade  extends Remote {
	 List<String> gettingFileNames(String searchTerm)throws RemoteException;
	    boolean importingFile(String fileName, String content)throws RemoteException;
	    String gettingFileContent(String fileName)throws RemoteException;
		boolean creatingFileWithCheck(String fileName, String content, Date date) throws SQLException ,RemoteException;
		boolean deletingFileFromDatabase(String fileName)throws RemoteException;
		boolean savingFile(String fileName, String[] newContent, String file)throws RemoteException;
		String[] gettingFileDetails(String fileName)throws RemoteException;
		List<String[]> listAllFiles()throws RemoteException;
		List<String> searchingFileNames(String searchTerm)throws RemoteException;
		boolean savingContentWithPagination(int textFileId, String content)throws RemoteException;
		public int gettingFileIdByName(String fileName)throws RemoteException;
		public String transliterate(String content)throws RemoteException;
		public String lemmatize(String word)throws RemoteException;
}
