package laureline.frames;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.SwingConstants;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JList;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import java.sql.*;
import java.awt.Component;
import javax.swing.border.EtchedBorder;
import java.awt.Color;
import javax.swing.JTextField;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.ActionEvent;
import com.mysql.jdbc.Connection;
import com.mysql.jdbc.Statement;

public class Form1 extends JFrame {

	private JPanel panelPrincipal;
	private JTextField txtModifCode;
	private JTextField txtModifLibelle;
	private JTextField txtAjoutCode;
	private JTextField txtAjoutLibelle;
	private JTextField txtFiltreCode;
	private static String DRIVER_SGBD = "org.gjt.mm.mysql.Driver"; 					// nom du driver d'accès à MySql
	private static String nomBase = "jdbc:mysql://localhost/lycee";
	private static String userId = "root";
	private static String pwd = "";
	private static Connection cnx; 													// la connexion à la base de données
	private static final long serialVersionUID = 1L;
	private JList<String> listMatieres;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Form1 frame = new Form1();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
	
	// cette procédure affiche les matières dans le contrôle listMatieres
	// elle utilise un objet de la classe ResultSet pour stocker le jeu de données (jdd)
	// obtenu avec une requête SQL de type Select	
	private void afficherDonnees() throws SQLException 
	{ 
		// requête SQL de sélection des données 
		String req; 
		req = "Select * from Matieres order by CodeMatiere"; 
		Statement cmd; 							// la source de données (avec requête Select) 
		ResultSet jdd = null; 					// contient le jeu de données 
		String uneLigne; 						// une ligne de texte à ajouter à listeElements 
		
		// le modèle permettant d'alimenter le composant JList : 
		DefaultListModel<String> listeElements = new DefaultListModel<String>(); 
		try 
		{ 
			cmd = (Statement) cnx.createStatement(); 		// prépare l'extraction de données 
			jdd = cmd.executeQuery(req); 		// et extrait les données 
			
			// boucle de remplissage du modèle listeElements 
			while (jdd.next()) // pour chaque enregistrement... 
			{ 
				// traitement de l'enregistrement : ajout d'une ligne de texte dans listeElements 
				uneLigne = Outils.completerChaine(jdd.getString("CodeMatiere") , 5); 
				uneLigne = uneLigne + " - " + jdd.getString("LibelleMatiere"); 
				listeElements.addElement(uneLigne); 
			} 
		}
		catch (Exception ex) 
		{ 
			String msg = "Problème de lecture des données \r\n" + ex.getMessage(); 
			Outils.afficher(msg, "Problème"); 
		} 
		try
		{ 
			// affectation du modèle listeElements au JList listMatieres 
			listMatieres.setModel(listeElements); 
		} 
		catch (Exception ex) 
		{ 
			
		} 
		
			// suppression du jeu de données 
			jdd = null;
			cmd = null;
			
			// sélection automatique de la première ligne du contrôle listMatieres 
			if (listeElements.getSize() > 0) this.listMatieres.setSelectedIndex(0); 
		}
	// destructeur du formulaire (il assure la déconnexion de la base de données)
	public void finalize() 
	{ 
		try 
		{ 
			cnx.close();
		} 
		catch (SQLException ex) 
		{ 
			
		}
		finally
		{
			
		} 
	} // fin du destructeur
	/**
	 * Create the frame.
	 */
	public Form1() {
		
		try 
		{ 
			// chargement du pilote d'accès à MySql 
			Class.forName(DRIVER_SGBD); 
			try 
			{ 
				// connexion à la base de données
				cnx = (Connection) DriverManager.getConnection(nomBase, userId, pwd);
				// affichage des données dans le contrôle ListBoxMatieres
				afficherDonnees();
			} 
			catch(Exception ex) 
			{ 
					String msg = "Problème de connexion à la base de données \r\n" + ex.getMessage(); Outils.afficher(msg, "Problème"); 
			}
		}
		catch (ClassNotFoundException ex) 
		{ 
			String msg = "Problème de chargement du pilote d'accès à MySql \r\n" + ex.getMessage();
			Outils.afficher(msg, "Problème");
		}
		
		setTitle("Gestion des matières");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1200, 850);
		panelPrincipal = new JPanel();
		panelPrincipal.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(panelPrincipal);
		panelPrincipal.setLayout(null);
		
		JLabel lblGestionDesMatieres = new JLabel("Gestion des matières");
		lblGestionDesMatieres.setFont(new Font("Arial", Font.PLAIN, 20));
		lblGestionDesMatieres.setBounds(580, 52, 195, 25);
		panelPrincipal.add(lblGestionDesMatieres);
		
		JPanel panelSupprimer = new JPanel();
		panelSupprimer.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Supprimer l'enregistrement s\u00E9lectionn\u00E9", TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
		panelSupprimer.setBounds(580, 458, 500, 65);
		panelPrincipal.add(panelSupprimer);
		panelSupprimer.setLayout(null);
		
		JButton btnSupprimer = new JButton("Supprimer");
		btnSupprimer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// cette procédure événementielle s'exécute quand on clique sur le bouton btnSupprimer 
				String msg; 
				String req; // requête SQL de type Delete 
				if (listMatieres.getSelectedValue().equals("")) 
				{ 
					msg = "Il faut sélectionner un enregistrement"; Outils.afficher(msg, "Erreur"); 
				} 
				else 
				{ 
					// construction de la requête suppression 
					req = "Delete from Matieres where CodeMatiere = '"; 
					req += listMatieres.getSelectedValue().substring(0, 5).trim() + "'"; 
					try 
					{ 
						Statement cmd = (Statement) cnx.createStatement(); // prépare la requête 
						cmd.executeUpdate(req); // exécute la requête 
						afficherDonnees(); // affiche les données (avec une ligne en plus et un nouveau tri) 
					} 
					catch (Exception ex) 
					{ 
						// une erreur d'exécution s'est produite 
						msg = ex.getMessage() + "\r\n" + 
						req; Outils.afficher(msg, "Erreur");
					} 
				}																		
			}
		});
		
		btnSupprimer.setFont(new Font("Arial", Font.PLAIN, 20));
		btnSupprimer.setBounds(150, 25, 150, 30);
		panelSupprimer.add(btnSupprimer);
		
		JPanel panelAjouter = new JPanel();
		panelAjouter.setBounds(580, 78, 500, 180);
		panelPrincipal.add(panelAjouter);
		panelAjouter.setLayout(null);
		panelAjouter.setFont(new Font("Arial", Font.PLAIN, 20));
		panelAjouter.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Ajouter", TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
		
		JLabel lblAjoutCode = new JLabel("Code :");
		lblAjoutCode.setIconTextGap(0);
		lblAjoutCode.setHorizontalTextPosition(SwingConstants.LEADING);
		lblAjoutCode.setFont(new Font("Arial", Font.PLAIN, 20));
		lblAjoutCode.setAlignmentY(0.0f);
		lblAjoutCode.setBounds(52, 44, 70, 25);
		panelAjouter.add(lblAjoutCode);
		
		JLabel lblAjoutLibelle = new JLabel("Libellé :");
		lblAjoutLibelle.setFont(new Font("Arial", Font.PLAIN, 20));
		lblAjoutLibelle.setBounds(52, 100, 70, 25);
		panelAjouter.add(lblAjoutLibelle);
		
		txtAjoutCode = new JTextField();
		txtAjoutCode.setColumns(10);
		txtAjoutCode.setBounds(150, 45, 96, 25);
		panelAjouter.add(txtAjoutCode);
		
		txtAjoutLibelle = new JTextField();
		txtAjoutLibelle.setColumns(10);
		txtAjoutLibelle.setBounds(150, 100, 300, 25);
		panelAjouter.add(txtAjoutLibelle);
		
		JButton btnAjouter = new JButton("Ajouter");
		btnAjouter.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// cette procédure événementielle s'exécute quand on clique sur le bouton btnAjouter
				String msg; 
				String req; // requête SQL de type Insert 
				if (txtAjoutCode.getText().equals("") || txtAjoutLibelle.getText().equals("")) 
				{ 
					msg = "Les données doivent être saisies"; 
					Outils.afficher(msg, "Erreur");
				} 
				else 
				{ 
					// construction de la requête d'insertion 
					req = "Insert into Matieres (CodeMatiere, LibelleMatiere) values "; 
					req += "( '" + txtAjoutCode.getText().toUpperCase() + "'"; 
					req += ", '" + txtAjoutLibelle.getText() + "')"; 
					try 
					{ 
						Statement cmd = (Statement) cnx.createStatement(); 
						// prépare la requête 
						cmd.executeUpdate(req); 	// exécute la requête 
						afficherDonnees(); 		// affiche les données (avec une ligne en plus et un nouveau tri) 
					} 
					catch (Exception ex)
					{ 
						// une erreur d'exécution s'est produite
						msg = ex.getMessage() + "\r\n" + req; 
						Outils.afficher(msg, "Erreur"); 
					}					
				}
			}
		});
		btnAjouter.setFont(new Font("Arial", Font.PLAIN, 20));
		btnAjouter.setBounds(150, 140, 100, 30);
		panelAjouter.add(btnAjouter);
		
		JPanel panelModifier = new JPanel();
		panelModifier.setBounds(580, 268, 500, 180);
		panelPrincipal.add(panelModifier);
		panelModifier.setFont(new Font("Arial", Font.PLAIN, 20));
		panelModifier.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Modifier", TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
		panelModifier.setLayout(null);
		
		JLabel lblModifCode = new JLabel("Code :");
		lblModifCode.setBounds(52, 44, 70, 25);
		lblModifCode.setIconTextGap(0);
		lblModifCode.setHorizontalTextPosition(SwingConstants.LEADING);
		lblModifCode.setFont(new Font("Arial", Font.PLAIN, 20));
		lblModifCode.setAlignmentY(Component.TOP_ALIGNMENT);
		panelModifier.add(lblModifCode);
		
		JLabel lblModifLibelle = new JLabel("Libellé :");
		lblModifLibelle.setFont(new Font("Arial", Font.PLAIN, 20));
		lblModifLibelle.setBounds(52, 100, 70, 25);
		panelModifier.add(lblModifLibelle);
		
		txtModifCode = new JTextField();
		txtModifCode.setBounds(150, 45, 96, 25);
		panelModifier.add(txtModifCode);
		txtModifCode.setColumns(10);
		
		txtModifLibelle = new JTextField();
		txtModifLibelle.setBounds(150, 100, 300, 25);
		panelModifier.add(txtModifLibelle);
		txtModifLibelle.setColumns(10);
		
		JButton btnModifier = new JButton("Modifier");
		btnModifier.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// cette procédure événementielle s'exécute quand on clique sur le bouton btnModifier 
				String msg; 
				String req; // requête SQL de type Update 
				if (txtModifCode.getText().equals("") || txtModifLibelle.getText().equals("") ) 
				{ 
					msg = "Les données doivent être saisies"; 
					Outils.afficher(msg, "Erreur");
				} 
				else 
				{ 
					// construction de la requête de mse à jour 
					req = "Update Matieres"; 
					req += " set LibelleMatiere = '" + txtModifLibelle.getText() + "'"; 
					req += " where CodeMatiere = '" + txtModifCode.getText() + "'"; 
					try 
					{ 
						Statement cmd = (Statement) cnx.createStatement(); // prépare la requête 
						cmd.executeUpdate(req); // exécute la requête 
						afficherDonnees(); // affiche les données (avec une ligne en plus et un nouveau tri) 
					} 
					catch (Exception ex) 
					{ 
						// une erreur d'exécution s'est produite 
						msg = ex.getMessage() + "\r\n" + req; 
						Outils.afficher(msg, "Erreur");
					}											
				}
			}
		});
		btnModifier.setFont(new Font("Arial", Font.PLAIN, 20));
		btnModifier.setBounds(150, 140, 125, 30);
		panelModifier.add(btnModifier);
		
		listMatieres.addListSelectionListener((ListSelectionListener) new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				// cette procédure événementielle s'exécute quand on change la sélection dans listMatieres 
				txtModifCode.setText(((String) listMatieres.getSelectedValue()).substring(0, 5)); 
				txtModifLibelle.setText(((String) listMatieres.getSelectedValue()).substring(8, ((String) listMatieres.getSelectedValue()).length()));
			}
		});
		listMatieres.setBounds(47, 77, 500, 600);
		panelPrincipal.add(listMatieres);
		
		JPanel panelFiltrer = new JPanel();
		panelFiltrer.setBounds(580, 546, 500, 80);
		panelPrincipal.add(panelFiltrer);
		panelFiltrer.setLayout(null);
		panelFiltrer.setFont(new Font("Arial", Font.PLAIN, 20));
		panelFiltrer.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Filtrer par le début du code", TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
		
		JLabel lblFiltreCode = new JLabel("Code :");
		lblFiltreCode.setIconTextGap(0);
		lblFiltreCode.setHorizontalTextPosition(SwingConstants.LEADING);
		lblFiltreCode.setFont(new Font("Arial", Font.PLAIN, 20));
		lblFiltreCode.setAlignmentY(0.0f);
		lblFiltreCode.setBounds(52, 26, 70, 25);
		panelFiltrer.add(lblFiltreCode);
		
		txtFiltreCode = new JTextField();
		
			
		txtFiltreCode.setColumns(10);
		txtFiltreCode.setBounds(150, 25, 96, 25);
		panelFiltrer.add(txtFiltreCode);
		
		JButton btnQuitter = new JButton("Quitter");
		btnQuitter.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		btnQuitter.setFont(new Font("Arial", Font.PLAIN, 20));
		btnQuitter.setBounds(731, 647, 115, 30);
		panelPrincipal.add(btnQuitter);				
	}
	
	private class TxtFiltreCodeKeyListener extends KeyAdapter { 
		@Override public void keyReleased(KeyEvent e) 
		{ 
			// cette procédure s'exécute APRES l'appui d'une touche quand le focus est dans txtFiltreCode 
			try
			{ 
				afficherDonnees(); 
			} 
			catch (SQLException e1) 
			{ 
				
			} 
		} 
	}
}
