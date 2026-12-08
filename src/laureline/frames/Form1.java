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

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.awt.Component;
import javax.swing.border.EtchedBorder;
import java.awt.Color;
import javax.swing.JTextField;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.ActionEvent;

public class Form1 extends JFrame {

	private JPanel panelPrincipal;
	private JTextField txtModifCode;
	private JTextField txtModifLibelle;
	private JTextField txtAjoutCode;
	private JTextField txtAjoutLibelle;
	private JTextField txtFiltreCode;
	// le pilote JDBC de MySql (Connector/J) est chargé automatiquement s'il est dans le classpath
	private static String nomBase = "jdbc:mysql://localhost/lycee";
	private static String userId = "root";
	private static String pwd = "";
	private static Connection cnx; 													// la connexion à la base de données
	private static final long serialVersionUID = 1L;
	private JList<String> listMatieres;

	// séparateur entre le code et le libellé dans les lignes de listMatieres
	private static final String SEPARATEUR = " - ";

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
	// seules les matières dont le code commence par le texte de txtFiltreCode sont affichées
	private void afficherDonnees() throws SQLException
	{
		// requête SQL de sélection des données (le ? reçoit le filtre sur le début du code)
		String req = "Select * from Matieres where CodeMatiere like ? order by CodeMatiere";
		String uneLigne; 						// une ligne de texte à ajouter à listeElements

		// le modèle permettant d'alimenter le composant JList :
		DefaultListModel<String> listeElements = new DefaultListModel<String>();
		try (PreparedStatement cmd = cnx.prepareStatement(req)) 	// prépare l'extraction de données
		{
			cmd.setString(1, echapperLike(txtFiltreCode.getText().trim()) + "%");
			try (ResultSet jdd = cmd.executeQuery()) 			// et extrait les données
			{
				// boucle de remplissage du modèle listeElements
				while (jdd.next()) // pour chaque enregistrement...
				{
					// traitement de l'enregistrement : ajout d'une ligne de texte dans listeElements
					uneLigne = Outils.completerChaine(jdd.getString("CodeMatiere") , 5);
					uneLigne = uneLigne + SEPARATEUR + jdd.getString("LibelleMatiere");
					listeElements.addElement(uneLigne);
				}
			}
		}
		catch (Exception ex)
		{
			String msg = "Problème de lecture des données \r\n" + ex.getMessage();
			Outils.afficher(msg, "Problème");
		}

		// affectation du modèle listeElements au JList listMatieres
		listMatieres.setModel(listeElements);

		// sélection automatique de la première ligne du contrôle listMatieres
		if (listeElements.getSize() > 0) this.listMatieres.setSelectedIndex(0);
		else
		{
			txtModifCode.setText("");
			txtModifLibelle.setText("");
		}
	}

	// échappe les caractères spéciaux de LIKE (% et _) pour filtrer sur le texte saisi tel quel
	private static String echapperLike(String texte)
	{
		return texte.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

	// renvoie le code de la matière sélectionnée dans listMatieres (null si aucune sélection)
	private String getCodeSelectionne()
	{
		String ligne = listMatieres.getSelectedValue();
		if (ligne == null) return null;
		return ligne.substring(0, ligne.indexOf(SEPARATEUR)).trim();
	}

	// renvoie le libellé de la matière sélectionnée dans listMatieres (null si aucune sélection)
	private String getLibelleSelectionne()
	{
		String ligne = listMatieres.getSelectedValue();
		if (ligne == null) return null;
		return ligne.substring(ligne.indexOf(SEPARATEUR) + SEPARATEUR.length());
	}

	// exécute une requête de mise à jour (Insert, Update ou Delete) puis réaffiche les données
	private void executerMiseAJour(String req, String... parametres)
	{
		try (PreparedStatement cmd = cnx.prepareStatement(req)) // prépare la requête
		{
			for (int i = 0; i < parametres.length; i++) cmd.setString(i + 1, parametres[i]);
			cmd.executeUpdate(); 	// exécute la requête
			afficherDonnees(); 		// affiche les données (avec une ligne en plus et un nouveau tri)
		}
		catch (Exception ex)
		{
			// une erreur d'exécution s'est produite
			String msg = ex.getMessage() + "\r\n" + req;
			Outils.afficher(msg, "Erreur");
		}
	}

	// ferme la connexion à la base de données (appelée à la fermeture de la fenêtre)
	private static void fermerConnexion()
	{
		try
		{
			if (cnx != null) cnx.close();
		}
		catch (SQLException ex)
		{

		}
	}

	/**
	 * Create the frame.
	 */
	public Form1() {

		setTitle("Gestion des matières");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 1200, 850);
		panelPrincipal = new JPanel();
		panelPrincipal.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(panelPrincipal);
		panelPrincipal.setLayout(null);

		// la connexion est fermée quand la fenêtre se ferme (croix ou bouton Quitter)
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				fermerConnexion();
			}
		});

		JLabel lblGestionDesMatieres = new JLabel("Gestion des matières");
		lblGestionDesMatieres.setFont(new Font("Arial", Font.PLAIN, 20));
		lblGestionDesMatieres.setBounds(580, 40, 300, 25);
		panelPrincipal.add(lblGestionDesMatieres);

		JPanel panelSupprimer = new JPanel();
		panelSupprimer.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Supprimer l'enregistrement sélectionné", TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
		panelSupprimer.setBounds(580, 458, 500, 65);
		panelPrincipal.add(panelSupprimer);
		panelSupprimer.setLayout(null);

		JButton btnSupprimer = new JButton("Supprimer");
		btnSupprimer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// cette procédure événementielle s'exécute quand on clique sur le bouton btnSupprimer
				String code = getCodeSelectionne();
				if (code == null)
				{
					Outils.afficher("Il faut sélectionner un enregistrement", "Erreur");
				}
				else
				{
					// requête de suppression
					executerMiseAJour("Delete from Matieres where CodeMatiere = ?", code);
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
		lblAjoutLibelle.setBounds(52, 100, 90, 25);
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
				String code = txtAjoutCode.getText().trim().toUpperCase();
				String libelle = txtAjoutLibelle.getText().trim();
				if (code.equals("") || libelle.equals(""))
				{
					Outils.afficher("Les données doivent être saisies", "Erreur");
				}
				else
				{
					// requête d'insertion
					executerMiseAJour("Insert into Matieres (CodeMatiere, LibelleMatiere) values (?, ?)", code, libelle);
				}
			}
		});
		btnAjouter.setFont(new Font("Arial", Font.PLAIN, 20));
		btnAjouter.setBounds(150, 140, 125, 30);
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
		lblModifLibelle.setBounds(52, 100, 90, 25);
		panelModifier.add(lblModifLibelle);

		// le code identifie la matière à modifier : il n'est pas modifiable
		txtModifCode = new JTextField();
		txtModifCode.setEditable(false);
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
				String code = txtModifCode.getText().trim();
				String libelle = txtModifLibelle.getText().trim();
				if (code.equals("") || libelle.equals(""))
				{
					Outils.afficher("Les données doivent être saisies", "Erreur");
				}
				else
				{
					// requête de mise à jour
					executerMiseAJour("Update Matieres set LibelleMatiere = ? where CodeMatiere = ?", libelle, code);
				}
			}
		});
		btnModifier.setFont(new Font("Arial", Font.PLAIN, 20));
		btnModifier.setBounds(150, 140, 125, 30);
		panelModifier.add(btnModifier);

		listMatieres = new JList<String>();
		listMatieres.setFont(new Font("Monospaced", Font.PLAIN, 16));
		listMatieres.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {
				// cette procédure événementielle s'exécute quand on change la sélection dans listMatieres
				if (e.getValueIsAdjusting() || listMatieres.getSelectedValue() == null) return;
				txtModifCode.setText(getCodeSelectionne());
				txtModifLibelle.setText(getLibelleSelectionne());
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
		txtFiltreCode.addKeyListener(new TxtFiltreCodeKeyListener());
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

		// une fois tous les contrôles créés : connexion à la base de données
		// et affichage des données dans le contrôle listMatieres
		try
		{
			cnx = DriverManager.getConnection(nomBase, userId, pwd);
			afficherDonnees();
		}
		catch (SQLException ex)
		{
			String msg = "Problème de connexion à la base de données \r\n" + ex.getMessage();
			Outils.afficher(msg, "Problème");
		}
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
