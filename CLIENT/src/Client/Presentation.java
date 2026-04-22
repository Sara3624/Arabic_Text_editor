package Client;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.rmi.RemoteException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;

import Common.IBLLFacade;
import Common.IDALFacade;

public class Presentation extends JFrame implements ActionListener{  
	private IBLLFacade brmi;
	private IDALFacade drmi;
	int start = 0;
	int end = 0;    
	int currentPage = 0;
	String[] lines;
	private static final long serialVersionUID = 1L;
	private JButton importButton, save, create, view, searchButton, analysisButton;
	private JTextArea text, text1;  
	private JTextField searchBar;  
	private JComboBox<String> font, suggestionsBox;
	Integer[] fontsize = {12, 16, 20};
	private JComboBox<Integer> size;
	String[] fontStyles = {"Arial", "Times New Roman", "Courier New"};
	private boolean isContentSaved;
	private String fileContent;
	private String fileName;
	private JFileChooser fileChooser;
	private JTextArea inputText;
	    
	public Presentation(IBLLFacade brmi) {
		this.brmi=brmi;
		setTitle("ArabicTextEditor");
		setSize(800, 500);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		text = new JTextArea();  
		importButton = new JButton("Import");
		save = new JButton("Save");
		create = new JButton("Create");
		view = new JButton("View");
		searchButton = new JButton("Search");
		font = new JComboBox<>(fontStyles);
		size = new JComboBox<>(fontsize);
		searchBar = new JTextField(15); 
		inputText = new JTextArea();
		suggestionsBox = new JComboBox<>();        
		JScrollPane pane = new JScrollPane(inputText);
		JScrollPane scrollPane = new JScrollPane(text);  
		JPanel topPanel = new JPanel();
		topPanel.setLayout(new FlowLayout());
		topPanel.add(new JLabel("Font:"));
		topPanel.add(font);
		topPanel.add(new JLabel("Font Size:"));
		topPanel.add(size);
		topPanel.add(new JLabel("Search:"));
		topPanel.add(save);
		topPanel.add(importButton);
		topPanel.add(create);
		topPanel.add(view);
		add(topPanel, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);  
		add(pane, BorderLayout.CENTER);     
		save.addActionListener(this);
		create.addActionListener(this);
		view.addActionListener(this);
		searchButton.addActionListener(this);
		setVisible(true);
		searchBar.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				try {
					updateSuggestions(searchBar.getText(), suggestionsBox);
				} catch (RemoteException e1) {
					e1.printStackTrace();
				}	
			}
			@Override
			public void removeUpdate(DocumentEvent e) {
				try {
					updateSuggestions(searchBar.getText(), suggestionsBox);
				} catch (RemoteException e1) {
					e1.printStackTrace();
				}		
			}
			@Override
			public void changedUpdate(DocumentEvent e) {
				try {
					updateSuggestions(searchBar.getText(), suggestionsBox);
				} catch (RemoteException e1) {
					e1.printStackTrace();	
				}	
			}    
		});
		save.addActionListener(new ActionListener() {        
			@Override
			public void actionPerformed(ActionEvent e) {
				if (isContentSaved) {
					JOptionPane.showMessageDialog(null, "Content has already been saved to the database.");
					return;
				}
				try {
					String result = brmi.saveImportedFileToDatabase(fileContent, fileName);
					JOptionPane.showMessageDialog(null, result);
					isContentSaved = true;
					text.setText("");
				} catch (NoSuchAlgorithmException | RemoteException e1) {   
					e1.printStackTrace();   
				}	
			}    
		});

	        
		suggestionsBox.addActionListener(new ActionListener() {
	    
			@Override
			public void actionPerformed(ActionEvent e) {
				// Only update searchBar when a suggestion is actively selected
				if (suggestionsBox.getSelectedItem() != null && suggestionsBox.isPopupVisible()) {
					String selectedFile = suggestionsBox.getSelectedItem().toString();
					searchBar.setText(selectedFile); // Set the selected suggestion in the search bar
					try {
						loadFileContent(selectedFile);
					} catch (RemoteException e1) {
						// TODO Auto-generated catch block				
						e1.printStackTrace();		
					} // Load content for selected file      
				}     
			}  
		});
		fileChooser = new JFileChooser();
	    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files", "txt"));
//view button 
	    view.addActionListener(new ActionListener() {
	    	@Override  
			public void actionPerformed(ActionEvent e) {
	    		try {
	    				viewFilesWindow();
	    			} catch (RemoteException e1) {
	    				// TODO Auto-generated catch block
	    				e1.printStackTrace();
	    				} 
	        }
	   });
	        
	        
	       
	    // import with threading 
	    
	    importButton.addActionListener(new ActionListener() {
	    	@Override       
	    	public void actionPerformed(ActionEvent e) {       
	    		int returnValue = fileChooser.showOpenDialog(null);
	    		if (returnValue == JFileChooser.APPROVE_OPTION) {
	    			File selectedFile = fileChooser.getSelectedFile();
	                // Use a SwingWorker for threading
	                SwingWorker<Void, Void> worker = new SwingWorker<>() {
	                	private String fileContent;
	                	@Override
	                	protected Void doInBackground() {
	                		// Perform the long-running task here
	                        try {
	    						// Get the content from the import method
	    						fileContent = brmi.importTextFile(selectedFile);
	    						// Check if the content is null or empty
	    						if (fileContent == null || fileContent.trim().isEmpty()) {
	                            
	    							fileContent = "Error: File content is empty or could not be loaded.";
	                                }
	                            } catch (IOException ex) {
	                                fileContent = "Error: " + ex.getMessage();
	                                ex.printStackTrace();
	                            }
	                            return null;
	                        }

	                	@Override
	                    protected void done() {
	                		// Update the UI with the results
	                		if (fileContent.startsWith("Invalid")) {
	                			JOptionPane.showMessageDialog(null, fileContent);
	                         } else if (fileContent.startsWith("Error:")) {
	                            		JOptionPane.showMessageDialog(null, fileContent);
	                       	} else {
	                       		// Create a custom JDialog to display the imported content
	                       		JDialog dialog = new JDialog();
	                       		dialog.setTitle("Imported File Content");
	                       		dialog.setSize(600, 400);
	                       		dialog.setLocationRelativeTo(null); // Center the dialog
	                                // Create a JTextArea to display the content
	                       		JTextArea textArea = new JTextArea();
	                       		textArea.setText(fileContent);
	                       		textArea.setEditable(false); // Make it non-editable
	                       		textArea.setBackground(Color.WHITE); // Set background color to white
	                       		textArea.setLineWrap(true);
	                       		textArea.setWrapStyleWord(true); // Enable word wrapping
	                       	    // Add the JTextArea to a JScrollPane
	                       		JScrollPane scrollPane = new JScrollPane(textArea);
	                       		dialog.add(scrollPane, BorderLayout.CENTER);
	                       		// Add a close button
	                       		JButton closeButton = new JButton("Close");
	                       		closeButton.setPreferredSize(new Dimension(80, 30)); // Set smaller size for close button
	                       		closeButton.setBackground(Color.BLUE); // Set background color to blue
	                       		closeButton.setForeground(Color.WHITE); // Set text color to white for better visibility
	                       		closeButton.addActionListener(new ActionListener() {
	                       			@Override
	                       			public void actionPerformed(ActionEvent e) {
	                       				dialog.dispose(); // Close the dialog
	                                    	}
	                                	});
	                       		dialog.add(closeButton, BorderLayout.SOUTH);
	                                // Make the dialog visible
	                       		dialog.setVisible(true);
	                       		fileName = selectedFile.getName();
	                       		isContentSaved = false;
	                            	}
	                        	}
	                    	};

	                    // Execute the SwingWorker
	                    worker.execute();
	                }
	            }
	        });
	        
	        create.addActionListener(new ActionListener() {
	            @Override
	            public void actionPerformed(ActionEvent e) {
	            	 String fileName = JOptionPane.showInputDialog(null, "Enter file name:", "Save File", JOptionPane.PLAIN_MESSAGE);
	                 if (fileName != null && !fileName.trim().isEmpty()) {
	                     
						try {
							String message = brmi.createFile(fileName, inputText.getText());
							 JOptionPane.showMessageDialog(null, message, "Information", JOptionPane.INFORMATION_MESSAGE);
			                 
						} catch (RemoteException e1) {
							e1.printStackTrace();
						}
					}
	            }
	        });
	  
	        searchBar.addKeyListener((KeyListener) new KeyAdapter() {
	            @Override
	            public void keyReleased(KeyEvent e) {
	                String searchTerm = searchBar.getText();
	                if (!searchTerm.isEmpty()) {
	                    try {
							updateSuggestions(searchTerm, suggestionsBox);
						} catch (RemoteException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						} // Update suggestions based on input
	                }
	            }
	        });
	            
	        font.addActionListener(e -> updateTextAreaFont());
		     size.addActionListener(e -> updateTextAreaFont());


		        setVisible(true);

	    }
	      
	    protected void loadFileContent(String selectedFile) throws RemoteException {
	    	String content = brmi.getFileContent(selectedFile);
	        text.setText(content != null ? content : "No content found for the selected file.");

			
		}
	 
	    private void updateSuggestions(String searchTerm, JComboBox<String> suggestionsBox) throws RemoteException {
	        List<String> suggestions = brmi.getFileSuggestions(searchTerm);
	        suggestionsBox.removeAllItems();
	        for (String suggestion : suggestions) {
	            suggestionsBox.addItem(suggestion);
	        }
	        if (suggestions.isEmpty()) {
	            suggestionsBox.setPopupVisible(false);
	        } else {
	            suggestionsBox.setPopupVisible(true);
	        }
	    }

		
		private void displayAnalysisResults(String analysisType, Map<String, Double> results) {
		    DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Term", "Score"}, 0);
		    for (Map.Entry<String, Double> entry : results.entrySet()) {
		        tableModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
		    }

		    JTable resultTable = new JTable(tableModel);
		    JScrollPane scrollPane = new JScrollPane(resultTable);

		    JOptionPane.showMessageDialog(null, scrollPane, analysisType + " Results", JOptionPane.INFORMATION_MESSAGE);
		}

		
		
	private void handleAnalysisOption(String option) {
		    String document = text1.getText(); // Get the content of the current file
		    List<String> preprocessedText = preprocessArabicText(document); // Preprocess Arabic text
		    Map<String, Double> analysisResults = new HashMap<>();

		    switch (option) {
		        case "TF-IDF":
		            analysisResults = calculateTFIDF(preprocessedText);
		            break;

		        case "PMI":
		            analysisResults = calculatePMI(preprocessedText);
		            break;

		        case "PKL":
		            analysisResults = calculatePKL(preprocessedText);
		            break;

		        default:
		            JOptionPane.showMessageDialog(this, "Unknown Analysis Option", "Error", JOptionPane.ERROR_MESSAGE);
		            return;
		    }

		    // Display the results in a JTable
		    displayAnalysisResults(option, analysisResults);
		}

		
		
		
	private Map<String, Double> calculateTFIDF(List<String> tokens) {
	    Map<String, Double> tfidfScores = new HashMap<>();
	    Map<String, Integer> termFrequency = new HashMap<>();

	    // Calculate Term Frequency (TF)
	    for (String token : tokens) {
	        termFrequency.put(token, termFrequency.getOrDefault(token, 0) + 1);
	    }

	    // Calculate TF-IDF
	    for (String term : termFrequency.keySet()) {
	        double tf = termFrequency.get(term) / (double) tokens.size();
	        double idf = 1.0; // You can use a static IDF or calculate it dynamically
	        tfidfScores.put(term, tf * idf);
	    }
	    
	    return tfidfScores;
	}



	private Map<String, Double> calculatePMI(List<String> tokens) {
	    Map<String, Double> pmiScores = new HashMap<>();
	    Map<String, Integer> termFrequency = new HashMap<>();
	    Map<String, Integer> coOccurrence = new HashMap<>();
	    int totalTokens = tokens.size();

	    // Step 1: Calculate term frequencies
	    for (String token : tokens) {
	        termFrequency.put(token, termFrequency.getOrDefault(token, 0) + 1);
	    }

	    // Step 2: Calculate co-occurrences
	    for (int i = 0; i < tokens.size() - 1; i++) {
	        String term1 = tokens.get(i);
	        String term2 = tokens.get(i + 1);
	        
	        // We store the co-occurrence count for the term pair (term1, term2)
	        String termPair = term1 + " " + term2;
	        coOccurrence.put(termPair, coOccurrence.getOrDefault(termPair, 0) + 1);
	    }

	    for (String term1 : termFrequency.keySet()) {
	        for (String term2 : termFrequency.keySet()) {
	            if (!term1.equals(term2)) {
	                // Calculate probabilities P(term1), P(term2), and P(term1, term2)
	                double pTerm1 = (double) termFrequency.get(term1) / totalTokens;
	                double pTerm2 = (double) termFrequency.get(term2) / totalTokens;
	                String termPair = term1 + " " + term2;
	                double pTerm1Term2 = (double) coOccurrence.getOrDefault(termPair, 0) / totalTokens;

	                // Calculate PMI, ensuring no division by zero or negative values
	                if (pTerm1 > 0 && pTerm2 > 0 && pTerm1Term2 > 0) {
	                    double pmi = Math.log(pTerm1Term2 / (pTerm1 * pTerm2));
	                    pmiScores.put("PMI(" + term1 + ", " + term2 + ")", pmi);
	                }
	            }
	        }
	    }

	    return pmiScores;
	}



		private Map<String, Double> calculatePKL(List<String> tokens) {
		    Map<String, Double> distribution = calculateTermDistribution(tokens);  // P(x) - term distribution
		    int totalTokens = tokens.size();
		    int uniqueTermsCount = distribution.size();  // Q(x) - uniform distribution, based on unique terms
		    double klDivergence = 0.0;
		
		    // Uniform distribution assumption: Q(x) = 1 / uniqueTermsCount
		    double qValue = 1.0 / uniqueTermsCount;
		
		    // Step 1: Calculate Kullback-Leibler Divergence (PKL)
		    for (String token : distribution.keySet()) {
		        double pValue = distribution.get(token); // Actual distribution P(x)
		        
		        // If P(x) is zero, we can skip the term because it won't contribute to KL divergence
		        if (pValue > 0) {
		            // Avoid division by zero and log(0) errors
		            double klTerm = pValue * Math.log(pValue / qValue);
		            klDivergence += klTerm;
		        }
		    }
		
		    // Store and return the result
		    Map<String, Double> result = new HashMap<>();
		    result.put("PKL Divergence", klDivergence);
		    return result;
		}

		private Map<String, Double> calculateTermDistribution(List<String> tokens) {
		    Map<String, Integer> termFrequency = new HashMap<>();
		    for (String token : tokens) {
		        termFrequency.put(token, termFrequency.getOrDefault(token, 0) + 1);
		    }
		
		    int totalTokens = tokens.size();
		    Map<String, Double> termDistribution = new HashMap<>();
		
		    // Step 2: Normalize the term frequency to calculate the probability distribution P(x)
		    for (Map.Entry<String, Integer> entry : termFrequency.entrySet()) {
		        String term = entry.getKey();
		        double probability = (double) entry.getValue() / totalTokens;  // P(x) = term frequency / total tokens
		        termDistribution.put(term, probability);
		    }
		
		    return termDistribution;
		}


		private List<String> preprocessArabicText(String arabicText) {
			
		    if (arabicText == null || arabicText.isEmpty()) {
		        return new ArrayList<>();
		    }

		    // Normalize Arabic text
		    arabicText = normalizeArabicText(arabicText);

		    // Remove special characters, punctuation, and digits
		    arabicText = arabicText.replaceAll("[^\\p{IsArabic}\\s]", ""); // Keep only Arabic characters and spaces

		    // Tokenize the text into words
		    String[] tokens = arabicText.split("\\s+");

		    // Remove stopwords (extend the list as needed)
		    List<String> stopwords = Arrays.asList("و", "في", "على", "من", "إلى", "عن", "ما", "هذا", "لكن", "لأن");
		    List<String> filteredTokens = new ArrayList<>();
		    for (String token : tokens) {
		        if (!stopwords.contains(token)) {
		            filteredTokens.add(token);
		        }
		    }


		    return filteredTokens;
		}


		// Helper function to normalize Arabic text
		private String normalizeArabicText(String text) {
		    return text
		            .replace("أ", "ا")
		            .replace("إ", "ا")
		            .replace("آ", "ا")
		            .replace("ى", "ي")
		            .replace("ئ", "ي")
		            .replace("ة", "ه")
		            .replace("ؤ", "و")
		            .replaceAll("[ًٌٍَُِّْ]", ""); // Remove diacritics (Harakat)
		}


		private void updateTextAreaFont() {
		    String selectedFont = (String) font.getSelectedItem();
		    Integer selectedSize = (Integer) size.getSelectedItem();
		    if (selectedFont != null && selectedSize != null) {
		        inputText.setFont(new Font(selectedFont, Font.PLAIN, selectedSize));
		    }
	   }

	    private void scrollToFile(String fileName, DefaultTableModel tableModel, JTable fileTable) {
	        boolean fileFound = false;

	        for (int i = 0; i < tableModel.getRowCount(); i++) {
	            if (tableModel.getValueAt(i, 0).equals(fileName)) {
	                fileTable.setRowSelectionInterval(i, i); 
	                fileTable.scrollRectToVisible(fileTable.getCellRect(i, 0, true)); 
	                fileFound = true;
	                break;
	            }
	        }

	        if (!fileFound) {
	            JOptionPane.showMessageDialog(null, "File '" + fileName + "' does not exist in the list.", "File Not Found", JOptionPane.ERROR_MESSAGE);
	        }
	    }
	    
	   


	 // view presentation
	    public void viewFilesWindow() throws RemoteException{
	        JFrame viewFilesFrame = new JFrame("View Files");
	        viewFilesFrame.setSize(800, 600);
	        viewFilesFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	        viewFilesFrame.setLocationRelativeTo(null);

	        Color backgroundColor = new Color(240, 240, 240);
	        Color accentColor = new Color(33, 150, 243);
	        Color textColor = new Color(50, 50, 50);
	        Color tableHeaderColor = new Color(200, 200, 200);

	        viewFilesFrame.getContentPane().setBackground(backgroundColor);

	        JTextField fileNameField = new JTextField(20);
	        JButton searchButton = new JButton("Search File");
	        JButton showAllButton = new JButton("Show All Files");
	        JComboBox<String> suggestionsBox = new JComboBox<>();
	        suggestionsBox.setEditable(false);

	        searchButton.setBackground(accentColor);
	        searchButton.setForeground(Color.WHITE);
	        searchButton.setFocusPainted(false);
	        searchButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

	        showAllButton.setBackground(accentColor);
	        showAllButton.setForeground(Color.WHITE);
	        showAllButton.setFocusPainted(false);
	        showAllButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

	        DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"File Name", "Last Modified"}, 0) {
	            @Override
	            public boolean isCellEditable(int row, int column) {
	                return false; 
	            }
	        };

	        JTable fileTable = new JTable(tableModel);
	        fileTable.getTableHeader().setBackground(tableHeaderColor);
	        fileTable.getTableHeader().setFont(new Font("Sans-Serif", Font.BOLD, 12));
	        fileTable.setRowHeight(25);
	        fileTable.setFont(new Font("Sans-Serif", Font.PLAIN, 12));
	        fileTable.getTableHeader().setReorderingAllowed(false);
	        JScrollPane scrollPane = new JScrollPane(fileTable);
	        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

	        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
	        inputPanel.setBackground(backgroundColor);
	        inputPanel.add(new JLabel("File Name:"));
	        inputPanel.add(fileNameField);
	        inputPanel.add(suggestionsBox);
	        inputPanel.add(searchButton);
	        inputPanel.add(showAllButton);

	        JLabel openedFileLabel = new JLabel("Opened File: None");
	        openedFileLabel.setFont(new Font("Sans-Serif", Font.PLAIN, 14));
	        openedFileLabel.setForeground(textColor);

	        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
	        headerPanel.setBackground(backgroundColor);
	        headerPanel.add(openedFileLabel);

	        viewFilesFrame.setLayout(new BorderLayout());
	        viewFilesFrame.add(inputPanel, BorderLayout.NORTH);
	        viewFilesFrame.add(scrollPane, BorderLayout.CENTER);
	        viewFilesFrame.add(headerPanel, BorderLayout.SOUTH);

	        fileNameField.getDocument().addDocumentListener(new DocumentListener() {
	            public void insertUpdate(DocumentEvent e) { 
	            	try {
					updateSuggestions(fileNameField.getText(), suggestionsBox);
				} catch (RemoteException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				} }
	            public void removeUpdate(DocumentEvent e) { 
	            	try {
					updateSuggestions(fileNameField.getText(), suggestionsBox);
				} catch (RemoteException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				} }
	            public void changedUpdate(DocumentEvent e) { 
	            	try {
					updateSuggestions(fileNameField.getText(), suggestionsBox);
				} catch (RemoteException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				} }
	        });
	    
	        searchButton.addActionListener(new ActionListener() {
	            @Override
	            public void actionPerformed(ActionEvent e) {
	                String fileName = fileNameField.getText().trim();
	                if (fileName.isEmpty()) {
	                    JOptionPane.showMessageDialog(viewFilesFrame, "Please enter a file name to search.");
	                    return;
	                }
	                scrollToFile(fileName, tableModel, fileTable);
	                try {
						filterFiles(fileName, tableModel);
					} catch (RemoteException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
	            } 
	        });
	        
	        suggestionsBox.addActionListener(new ActionListener() {
	            @Override
	            public void actionPerformed(ActionEvent e) {
	                if (suggestionsBox.getSelectedItem() != null && suggestionsBox.isPopupVisible()) {
	                    String selectedFile = suggestionsBox.getSelectedItem().toString();
	                    fileNameField.setText(selectedFile);
	                    scrollToFile(selectedFile, tableModel, fileTable); 
	                    try {
							loadFileContent(selectedFile);
						} catch (RemoteException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
	                }
	            }
	        });

	        showAllButton.addActionListener(new ActionListener() {
	            @Override
	            public void actionPerformed(ActionEvent e) {
	                try {
						refreshFileList(tableModel);
					} catch (RemoteException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
	            }
	        });

	        fileTable.addMouseListener(new MouseAdapter() {
	            @Override
	            public void mouseClicked(MouseEvent e) {
	                int selectedRow = fileTable.getSelectedRow();
	                if (selectedRow != -1) {
	                    String selectedFileName = (String) tableModel.getValueAt(selectedRow, 0);
	                    try {
							openFileInNewWindow(selectedFileName, openedFileLabel);
						} catch (RemoteException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
	                }
	            }
	        });
	        refreshFileList(tableModel);

	        viewFilesFrame.setVisible(true);
	        
	    }

	    private void openFileInNewWindow(String fileName, JLabel openedFileLabel) throws RemoteException { 
	        
	        lines = brmi.getFileIdByName(fileName); 
	        if (lines != null) {
	           
	            JDialog fileDialog = new JDialog((JFrame) null, "File: " + fileName, true);
	            fileDialog.setSize(800, 600);
	            fileDialog.setLocationRelativeTo(null);
	            
	            JTextArea fileContentArea = new JTextArea(lines[0], 20, 40);
	            fileContentArea.setEditable(false); 
	            JScrollPane scrollPane = new JScrollPane(fileContentArea);
	            
	            text1 = fileContentArea;
	            JButton editButton = new JButton("Edit File");
	            JButton saveButton = new JButton("Save Changes");
	            JButton closeButton = new JButton("Close");
	            JButton delete = new JButton("Delete");
	            JButton SegmentButton = new JButton("Segmentation");
	            analysisButton = new JButton("Statistical Analysis");
	            
	            JButton posTaggingButton = new JButton("POS Tagging");
	            JButton stemmingButton = new JButton("Stemming");
	            JButton exportButton = new JButton("Export");
	            
	            JComboBox<String> fontComboBox = new JComboBox<>(fontStyles);
	            JComboBox<Integer> fontSizeComboBox = new JComboBox<>(fontsize);

	            fontComboBox.setEnabled(false);
	            fontSizeComboBox.setEnabled(false);
	            
	            //auto save
	            ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
	            AtomicBoolean isEditing = new AtomicBoolean(false);

	            Runnable autoSaveTask = () -> {
	                if (isEditing.get()) {
	                    SwingUtilities.invokeLater(() -> {
	                        String[] newContent = fileContentArea.getText().split("\\n");
	                        String fileType = "txt";
	                        try {
								brmi.saveImportedFileToDatabase(fileType, fileName);
							} catch (RemoteException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							} catch (NoSuchAlgorithmException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
	                        System.out.println("Auto-saved file: " + fileName);
	                    });
	                }
	            };
	          
	            analysisButton.addActionListener(this);
	            
	            String selectedFont = (String) fontComboBox.getSelectedItem();
	            Integer selectedSize = (Integer) fontSizeComboBox.getSelectedItem();
	            fileContentArea.setFont(new Font(selectedFont, Font.PLAIN, selectedSize));

	            fontComboBox.addActionListener(e -> {
	                String newFont = (String) fontComboBox.getSelectedItem();
	                int newSize = (Integer) fontSizeComboBox.getSelectedItem();
	                fileContentArea.setFont(new Font(newFont, Font.PLAIN, newSize));
	            });

	            fontSizeComboBox.addActionListener(e -> {
	                String newFont = (String) fontComboBox.getSelectedItem();
	                int newSize = (Integer) fontSizeComboBox.getSelectedItem();
	                fileContentArea.setFont(new Font(newFont, Font.PLAIN, newSize));
	            });
	            
	            saveButton.setEnabled(false);
	            searchButton.setEnabled(false);
	            
	            JPopupMenu analysisMenu = new JPopupMenu();
	            JMenuItem tfidfItem = new JMenuItem("TF-IDF");
	            JMenuItem pmiItem = new JMenuItem("PMI");
	            JMenuItem pklItem = new JMenuItem("PKL");

	    		analysisMenu.add(tfidfItem);
	            analysisMenu.add(pmiItem);
	            analysisMenu.add(pklItem);
	            
	            analysisButton.addActionListener(e -> {
	                analysisMenu.show(analysisButton, analysisButton.getWidth() / 2, analysisButton.getHeight());
	            });

	            // Add action listeners for menu items
	            tfidfItem.addActionListener(e -> handleAnalysisOption("TF-IDF"));
	            pmiItem.addActionListener(e -> handleAnalysisOption("PMI"));
	            pklItem.addActionListener(e -> handleAnalysisOption("PKL"));

	      

	            editButton.addActionListener(new ActionListener() {
	                @Override
	                public void actionPerformed(ActionEvent e) {
	                    fileContentArea.setEditable(true);
	                    saveButton.setEnabled(true);
	                    editButton.setEnabled(false);
	                    searchButton.setEnabled(true);
	                    fontComboBox.setEnabled(true);
	                    fontSizeComboBox.setEnabled(true);
	                    
	                    //auto save 
	                    isEditing.set(true);
	                    executorService.scheduleWithFixedDelay(autoSaveTask, 2, 2, TimeUnit.SECONDS);
	                }
	            });
	            
	            delete.addActionListener(new ActionListener() {
	                @Override
	                public void actionPerformed(ActionEvent e) {
	                	int confirmation = JOptionPane.showConfirmDialog(fileDialog, "Are you sure you want to delete this file?", "Confirm Deletion",JOptionPane.YES_NO_OPTION);
	                    if (confirmation == JOptionPane.YES_OPTION) {
	                       
							try {
								String message = brmi.deleteFile(fileName);
								if (message.equals("File Deleted")) {
		                            fileDialog.dispose();
		                            openedFileLabel.setText("Opened File: None");
		                            JOptionPane.showMessageDialog(null, "File deleted successfully.");
		                        } else {
		                            JOptionPane.showMessageDialog(fileDialog, "Failed to delete file from database.");
		                        }
								JOptionPane.showMessageDialog(fileDialog, message, "Information", JOptionPane.INFORMATION_MESSAGE);
							} catch (RemoteException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}   
	                    }
	                }
	            });

	            
	            searchButton.addActionListener(e -> {
	                String searchTerm = searchBar.getText().trim();
	                if (!searchTerm.isEmpty()) {
	                    searchAndHighlightInTextArea(fileContentArea, searchTerm); 
	                } else {
	                    JOptionPane.showMessageDialog(this, "Please enter a search term.");
	                }
	            });

	            

	            saveButton.addActionListener(new ActionListener() {
	                @Override
	                public void actionPerformed(ActionEvent e) {
	                	int i = start;
	                	for(String line: fileContentArea.getText().split("\\n")){
	                		lines[i] = line;
	                	}
	                    String[] newContent;
	                    newContent = lines;
	                    String fileType = "txt"; 
	                    try {
							brmi.saveImportedFileToDatabase(selectedFont, fileName);

		                    fileContentArea.setEditable(false);
		                    saveButton.setEnabled(false);
		                    editButton.setEnabled(true);

		                    fontComboBox.setEnabled(false);
		                    fontSizeComboBox.setEnabled(false);

		                    JOptionPane.showMessageDialog(fileDialog, "File saved successfully.");
						} catch (RemoteException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						} catch (NoSuchAlgorithmException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
	                }
	            });

	            closeButton.addActionListener(new ActionListener() {
	                @Override
	                public void actionPerformed(ActionEvent e) {
	                	//auto save
	                	executorService.shutdown();
	                    fileDialog.dispose(); 
	                    openedFileLabel.setText("Opened File: None");
	                }
	            });
	            
	         // POS Tag
	            posTaggingButton.addActionListener(e -> {
	                String fileContent = fileContentArea.getText();
	                List<String> posTaggedList;
					try {
						posTaggedList = brmi.extractPOS(fileContent);
						String posTaggedContent = String.join("\n", posTaggedList); 
			               
		                JOptionPane.showMessageDialog(fileDialog, "POS Tagging applied to the content.");
		                openResultsWindow("POS Tagged", posTaggedContent);
					} catch (RemoteException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					} 
	                
	            });

	            // Stemm
	            stemmingButton.addActionListener(e -> {
	                String fileContent = fileContentArea.getText();
	                List<String> stemmedList;
					try {
						stemmedList = brmi.stemWords(fileContent);
		                String stemmedContent = String.join("\n", stemmedList); 
		                JOptionPane.showMessageDialog(fileDialog, "Stemming applied to the content.");
		                openResultsWindow("Stemmed Content", stemmedContent);
					} catch (RemoteException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					} 
	            });
	               
	            fileContentArea.setEditable(false);
	          
	            int totalPages = lines.length;

	            updateContentArea(fileContentArea, currentPage);
	            
	            JButton previousButton = new JButton("Previous");
	            JButton nextButton = new JButton("Next");
	            JLabel pageLabel = new JLabel("Page 1 of " + totalPages);

	            previousButton.addActionListener(e -> {
	                if (currentPage > 0) {
	                    currentPage--;
	                    updateContentArea(fileContentArea, currentPage);
	                    pageLabel.setText("Page " + (currentPage + 1) + " of " + totalPages);
	                }
	            });

	            nextButton.addActionListener(e -> {
	                if (currentPage < totalPages - 1) {
	                    currentPage++;
	                    updateContentArea(fileContentArea,  currentPage);
	                    pageLabel.setText("Page " + (currentPage + 1) + " of " + totalPages);
	                }
	            });

	            JPanel buttonPanel = new JPanel();
	            buttonPanel.add(previousButton);
	            buttonPanel.add(nextButton);
	            buttonPanel.add(pageLabel);
	            buttonPanel.add(editButton);
	            buttonPanel.add(saveButton);
	            buttonPanel.add(closeButton);
	            buttonPanel.add(searchButton);
	            buttonPanel.add(delete);
	            buttonPanel.add(SegmentButton);
	            buttonPanel.add(analysisButton);
	            buttonPanel.add(exportButton);
	            //postaggi
	            buttonPanel.add(posTaggingButton);
	            buttonPanel.add(stemmingButton);

	            // Context menu for transliteration
	            JPopupMenu contextMenu = new JPopupMenu();
	            JMenuItem transliterateOption = new JMenuItem("Transliterate");
	            JMenuItem lemmatizeOption = new JMenuItem("Lemmatize");

	            contextMenu.add(lemmatizeOption);
	            contextMenu.add(transliterateOption);
	            
	            fileContentArea.setComponentPopupMenu(contextMenu);
	            fileContentArea.setComponentPopupMenu(contextMenu);
	            
	            SegmentButton.addActionListener(new ActionListener() {
	                @Override
	                public void actionPerformed(ActionEvent e) {
	                    String currentContent = fileContentArea.getText();
	                    
	                    // Ensure that Segmentation object is available
	                    Segmentation segmentation = null;
	                    try {
	                        segmentation = new Segmentation();
	                    } catch (ClassNotFoundException | IOException ex) {
	                        JOptionPane.showMessageDialog(fileDialog, "Error initializing segmentation: " + ex.getMessage());
	                        return;
	                    }
	                    
	                    try {
	                        // Perform segmentation on the current text
	                        String segmentedText = segmentation.segmentArabicText(currentContent);
	                        fileContentArea.setText(segmentedText);
	                    } catch (Exception ex) {
	                        JOptionPane.showMessageDialog(fileDialog, "Error during segmentation: " + ex.getMessage());
	                    }
	                }
	            });
	            
	            lemmatizeOption.addActionListener(new ActionListener() {
	                @Override
	                public void actionPerformed(ActionEvent e) {
	                	String selectedText = fileContentArea.getSelectedText();
	                	if (selectedText != null && !selectedText.isEmpty()) {
	                	    // Split the selected text into individual Arabic words
	                	    List<String> words = Arrays.asList(selectedText.split("\\s+"));

	                	    // Create a 2D array to store words and their lemmatized versions
	                	    Object[][] data = new Object[words.size()][2];
	                	    for (int i = 0; i < words.size(); i++) {
	                	        String word = words.get(i);
	                	        
								try {
									 String lemma = brmi.lemmatizeWord(word);
									   // Fill the table data with the original word and its lemma
			                	        data[i][0] = word; // Original Arabic word
			                	        data[i][1] = lemma != null ? lemma : "Not Lemmatized"; // Lemma or failure message
			                	    
								} catch (RemoteException e1) {
									// TODO Auto-generated catch block
									e1.printStackTrace();
								} // Lemmatize the word

	                	     }

	                	    // Define column names
	                	    String[] columnNames = {"Arabic Word", "Lemma"};

	                	    // Create a JTable to display the results
	                	    JTable lemmatizationTable = new JTable(data, columnNames);
	                	    JScrollPane scrollPane = new JScrollPane(lemmatizationTable);

	                	    // Show the table in a dialog
	                	    JOptionPane.showMessageDialog(fileDialog, scrollPane, "Lemmatized Words", JOptionPane.INFORMATION_MESSAGE);
	                	} else {
	                	    JOptionPane.showMessageDialog(fileDialog, "Please select text to lemmatize.");
	                	}
	                }
	            });
	           
	            transliterateOption.addActionListener(e -> {
	                String selectedText = fileContentArea.getSelectedText();
	                if (selectedText != null && !selectedText.isEmpty()) {
	                    String transliteratedText;
						try {
							transliteratedText = brmi.transliterateAndStore(selectedText);
							 fileContentArea.replaceSelection(transliteratedText);
						} catch (RemoteException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						} 
	                   
	                } else {
	                    JOptionPane.showMessageDialog(fileDialog, "Please select text to transliterate.");
	                }
	            });
	            
	            exportButton.addActionListener(e -> {

	                if (lines == null || lines.length == 0) {
	                    JOptionPane.showMessageDialog(fileDialog, "There is no content to export.", "Error", JOptionPane.ERROR_MESSAGE);
	                    return;
	                }

	                // Concatenate all lines into a single string
	                StringBuilder fileContentBuilder = new StringBuilder();
	                for (String line : lines) {
	                    fileContentBuilder.append(line).append("\n"); // Append each line with a newline character
	                }
	                String fileContent = fileContentBuilder.toString();

	                // Prompt the user to choose a file location and name
	                JFileChooser fileChooser = new JFileChooser();
	                fileChooser.setSelectedFile(new File(fileName));

	                int userSelection = fileChooser.showSaveDialog(fileDialog);
	                if (userSelection == JFileChooser.APPROVE_OPTION) {
	                    File fileToSave = fileChooser.getSelectedFile();

	                    // Save the file content to the selected file
	                    try (FileOutputStream fos = new FileOutputStream(fileToSave)) {
	                        fos.write(fileContent.getBytes());
	                        JOptionPane.showMessageDialog(fileDialog, "File exported successfully to " + fileToSave.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
	                    } catch (IOException ex) {
	                        JOptionPane.showMessageDialog(fileDialog, "Error exporting file: " + ex.getMessage(), "Export Failed", JOptionPane.ERROR_MESSAGE);
	                    }
	                }
	            });
	            
	            
	            JPanel fontPanel = new JPanel();
	            fontPanel.add(new JLabel("Font:"));
	            fontPanel.add(fontComboBox);
	            fontPanel.add(new JLabel("Font Size:"));
	            fontPanel.add(fontSizeComboBox);
	            
	            fontPanel.add(new JLabel("Search:"));
	            fontPanel.add(searchBar);
	            fontPanel.add(searchButton);

	            fileDialog.getContentPane().add(fontPanel, BorderLayout.NORTH);
	            fileDialog.getContentPane().add(scrollPane, BorderLayout.CENTER);
	            fileDialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);
	         
	            fileDialog.setVisible(true);
	            openedFileLabel.setText("Opened File: " + fileName);
	        } else {
	            
	            JOptionPane.showMessageDialog(this, "File not found.");
	        }
	    }
	    
	    //POST Taging and Stemming Window
	    private void openResultsWindow(String title, String content) {
	    	
	        JDialog resultDialog = new JDialog((JFrame) null, title, true);
	        resultDialog.setSize(800, 600);
	        resultDialog.setLocationRelativeTo(null);

	        DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Word", "POS/Stem"}, 0);
	        String[] lines = content.split("\n");

	        for (String line : lines) {
	            if (line.trim().isEmpty()) continue;
	            String[] parts = line.split(",", 2);
	            if (parts.length == 2) {
	                String word = parts[0].replace("Word:", "").trim(); 
	                String stem = parts[1].replace("Stem:", "").trim(); 
	                tableModel.addRow(new Object[]{word, stem});
	            } else {
	                String word = line.replace("Word:", "").trim();
	                tableModel.addRow(new Object[]{word, "Not found"});
	            }
	        }

	        JTable resultTable = new JTable(tableModel);
	        resultTable.setFont(new Font("Sans-Serif", Font.PLAIN, 12));
	        resultTable.setRowHeight(25);
	        resultTable.getTableHeader().setFont(new Font("Sans-Serif", Font.BOLD, 12));
	        resultTable.getTableHeader().setReorderingAllowed(false);

	        JScrollPane scrollPane = new JScrollPane(resultTable);

	        resultDialog.getContentPane().add(scrollPane, BorderLayout.CENTER);

	        JButton closeButton = new JButton("Close");
	        closeButton.addActionListener(e -> resultDialog.dispose());

	        JPanel buttonPanel = new JPanel();
	        buttonPanel.add(closeButton);
	        resultDialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);

	        resultDialog.setVisible(true);
	    }
	    

		private void searchAndHighlightInTextArea(JTextArea textArea, String searchTerm) {
		    textArea.getHighlighter().removeAllHighlights();
		    String content = textArea.getText();
		    int startIndex = content.indexOf(searchTerm);
		
		    if (startIndex != -1) {
		        try {
		            while (startIndex >= 0) {
		                textArea.getHighlighter().addHighlight(startIndex, startIndex + searchTerm.length(), 
		                new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW));
		                startIndex = content.indexOf(searchTerm, startIndex + searchTerm.length());
		            }
		        } catch (BadLocationException ex) {
		            ex.printStackTrace();
		        }
		    } else {
		        JOptionPane.showMessageDialog(this, "Term not found.");
		    }
		}


	    private void updateContentArea(JTextArea textArea, int currentPage) {
	        textArea.setText(""); 
	        textArea.setText(lines[currentPage]);
	    }

	    private void filterFiles(String fileName, DefaultTableModel tableModel) throws RemoteException {
	        tableModel.setRowCount(0);
	        List<String[]> files;
			try {
				files = brmi.listFiles();
				for (String[] file : files) {
		            if (file[0].toLowerCase().contains(fileName.toLowerCase())) {
		                tableModel.addRow(file);
		            }
		        }
			} catch (RemoteException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	        
	    }
	    
	    

	    private void refreshFileList(DefaultTableModel tableModel) throws RemoteException {
	        tableModel.setRowCount(0);
	        List<String[]> files;
			try {
				files = brmi.listFiles();
				for (String[] file : files) {
		            tableModel.addRow(file);
		        }
			} catch (RemoteException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	        
	    }

		@Override
		public void actionPerformed(ActionEvent e) {
			if (e.getSource() == searchButton) {
	            String searchTerm = searchBar.getText();
	            try {
					loadFileContent(searchTerm);
				} catch (RemoteException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
	        }
		}
}
