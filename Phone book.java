import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

class PhonebookBST {
    private static final String CONTACTS_FILE = "contacts.txt";

    // Contact class to store name and phone number
    static class Contact {
        String name;
        String phoneNumber;

        public Contact(String name, String phoneNumber) {
            this.name = name;
            this.phoneNumber = phoneNumber;
        }

        public String toString() {
            return "Name: " + name + ", Phone: " + phoneNumber;
        }

        // Convert contact to file format
        public String toFileString() {
            return name + "," + phoneNumber;
        }

        // Create contact from file string
        public static Contact fromFileString(String fileString) {
            String[] parts = fileString.split(",", 2);
            if (parts.length == 2) {
                return new Contact(parts[0].trim(), parts[1].trim());
            }
            return null;
        }
    }

    // Node class for the BST
    static class Node {
        Contact contact;
        Node left;
        Node right;

        public Node(Contact contact) {
            this.contact = contact;
            this.left = null;
            this.right = null;
        }
    }

    // Binary Search Tree implementation
    static class BinarySearchTree {
        Node root;

        public BinarySearchTree() {
            this.root = null;
        }

        // Method to validate phone number
        private boolean isValidPhoneNumber(String phoneNumber) {
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                return false;
            }

            // Check each character in the phone number
            for (char c : phoneNumber.toCharArray()) {
                // Allow digits (0-9), asterisk (*), and hash (#)
                if (!Character.isDigit(c) && c != '*' && c != '#') {
                    return false;
                }
            }
            return true;
        }

        // Insert a new contact with phone number validation
        public boolean insert(Contact contact) {
            // Validate phone number before insertion
            if (!isValidPhoneNumber(contact.phoneNumber)) {
                System.out.println("Invalid phone number! Phone number can only contain digits (0-9), * and # symbols.");
                return false;
            }

            Node newNode = new Node(contact);

            if (root == null) {
                root = newNode;
                return true;
            }

            insertNode(root, newNode);
            return true;
        }

        // Helper method to insert a node
        private void insertNode(Node node, Node newNode) {
            // Compare by name (case-insensitive)
            if (newNode.contact.name.toLowerCase().compareTo(node.contact.name.toLowerCase()) < 0) {
                if (node.left == null) {
                    node.left = newNode;
                } else {
                    insertNode(node.left, newNode);
                }
            } else {
                if (node.right == null) {
                    node.right = newNode;
                } else {
                    insertNode(node.right, newNode);
                }
            }
        }

        // Search for a contact by exact name
        public Contact search(String name) {
            return searchNode(root, name.toLowerCase());
        }

        // Helper method to search for a node
        private Contact searchNode(Node node, String name) {
            if (node == null) {
                return null;
            }

            if (name.equals(node.contact.name.toLowerCase())) {
                return node.contact;
            }

            if (name.compareTo(node.contact.name.toLowerCase()) < 0) {
                return searchNode(node.left, name);
            }

            return searchNode(node.right, name);
        }

        // Search for contacts by partial name (prefix matching)
        public ArrayList<Contact> searchPartial(String partialName) {
            ArrayList<Contact> matches = new ArrayList<>();
            searchPartialNode(root, partialName.toLowerCase(), matches);
            return matches;
        }

        // Helper method for partial search
        private void searchPartialNode(Node node, String partialName, ArrayList<Contact> matches) {
            if (node == null) {
                return;
            }

            // Check if current node's name starts with the partial name
            if (node.contact.name.toLowerCase().startsWith(partialName)) {
                matches.add(node.contact);
            }

            // Recursively search left and right subtrees
            searchPartialNode(node.left, partialName, matches);
            searchPartialNode(node.right, partialName, matches);
        }

        // Search for contacts containing the search term anywhere in the name
        public ArrayList<Contact> searchContains(String searchTerm) {
            ArrayList<Contact> matches = new ArrayList<>();
            searchContainsNode(root, searchTerm.toLowerCase(), matches);
            return matches;
        }

        // Helper method for contains search
        private void searchContainsNode(Node node, String searchTerm, ArrayList<Contact> matches) {
            if (node == null) {
                return;
            }

            // Check if current node's name contains the search term
            if (node.contact.name.toLowerCase().contains(searchTerm)) {
                matches.add(node.contact);
            }

            // Recursively search left and right subtrees
            searchContainsNode(node.left, searchTerm, matches);
            searchContainsNode(node.right, searchTerm, matches);
        }

        // In-order traversal to get contacts in alphabetical order
        public ArrayList<Contact> inOrderTraversal() {
            ArrayList<Contact> contacts = new ArrayList<>();
            inOrderTraversalNode(root, contacts);
            return contacts;
        }

        // Helper method for in-order traversal
        private void inOrderTraversalNode(Node node, ArrayList<Contact> contacts) {
            if (node != null) {
                inOrderTraversalNode(node.left, contacts);
                contacts.add(node.contact);
                inOrderTraversalNode(node.right, contacts);
            }
        }

        // Remove a contact by name
        public void remove(String name) {
            root = removeNode(root, name.toLowerCase());
        }

        // Helper method to remove a node
        private Node removeNode(Node node, String name) {
            if (node == null) {
                return null;
            }

            if (name.compareTo(node.contact.name.toLowerCase()) < 0) {
                node.left = removeNode(node.left, name);
                return node;
            } else if (name.compareTo(node.contact.name.toLowerCase()) > 0) {
                node.right = removeNode(node.right, name);
                return node;
            } else {
                // Node with no children
                if (node.left == null && node.right == null) {
                    return null;
                }

                // Node with one child
                if (node.left == null) {
                    return node.right;
                }

                if (node.right == null) {
                    return node.left;
                }

                // Node with two children
                // Find the minimum value in the right subtree
                Node minValueNode = findMinNode(node.right);
                node.contact = minValueNode.contact;

                // Remove the in-order successor
                node.right = removeNode(node.right, minValueNode.contact.name.toLowerCase());
                return node;
            }
        }

        // Find the node with minimum value
        private Node findMinNode(Node node) {
            if (node.left == null) {
                return node;
            }
            return findMinNode(node.left);
        }

        // Update a contact's phone number with validation
        public boolean update(String name, String newPhoneNumber) {
            // Validate new phone number before updating
            if (!isValidPhoneNumber(newPhoneNumber)) {
                System.out.println("Invalid phone number! Phone number can only contain digits (0-9), * and # symbols.");
                return false;
            }

            Contact contact = search(name);
            if (contact != null) {
                contact.phoneNumber = newPhoneNumber;
                return true;
            }
            return false;
        }
    }

    // File handling methods
    public static void saveContactsToFile(BinarySearchTree bst) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CONTACTS_FILE))) {
            ArrayList<Contact> contacts = bst.inOrderTraversal();
            for (Contact contact : contacts) {
                writer.println(contact.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving contacts: " + e.getMessage());
        }
    }

    public static void loadContactsFromFile(BinarySearchTree bst) {
        try {
            if (!Files.exists(Paths.get(CONTACTS_FILE))) {
                System.out.println("Starting with empty phonebook.");
                return;
            }

            ArrayList<String> lines = new ArrayList<>(Files.readAllLines(Paths.get(CONTACTS_FILE)));
            int loadedCount = 0;

            for (String line : lines) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Contact contact = Contact.fromFileString(line);
                    if (contact != null) {
                        bst.insert(contact);
                        loadedCount++;
                    }
                }
            }

            if (loadedCount > 0) {
                System.out.println("Loaded " + loadedCount + " contacts from previous session.");
            }
        } catch (IOException e) {
            System.out.println("Error loading contacts: " + e.getMessage());
        }
    }

    // Phonebook application using BST
    public static void main(String[] args) {
        BinarySearchTree bst = new BinarySearchTree();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("===== Enhanced Phonebook Using Binary Search Tree =====");

        // Load contacts from file at startup
        loadContactsFromFile(bst);

        while (running) {
            System.out.println("\nMenu:");
            System.out.println("1. Add Contact");
            System.out.println("2. Search Contact (Smart Search)");
            System.out.println("3. Update Contact");
            System.out.println("4. Delete Contact");
            System.out.println("5. Display All Contacts");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    addContact(bst, scanner);
                    break;
                case 2:
                    smartSearchContact(bst, scanner);
                    break;
                case 3:
                    updateContact(bst, scanner);
                    break;
                case 4:
                    deleteContact(bst, scanner);
                    break;
                case 5:
                    displayAllContacts(bst);
                    break;
                case 6:
                    running = false;
                    // Auto-save contacts before exiting (silently)
                    saveContactsToFile(bst);
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

        scanner.close();
    }

    // Add a new contact with phone number validation
    private static void addContact(BinarySearchTree bst, Scanner scanner) {
        System.out.print("Enter name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        // Check if contact already exists
        if (bst.search(name) != null) {
            System.out.println("Contact with this name already exists.");
            return;
        }

        boolean validPhoneNumber = false;
        String phoneNumber = "";

        while (!validPhoneNumber) {
            System.out.print("Enter phone number (digits 0-9, * and # only): ");
            phoneNumber = scanner.nextLine().trim();
            if (phoneNumber.isEmpty()) {
                System.out.println("Phone number cannot be empty.");
                continue;
            }

            Contact newContact = new Contact(name, phoneNumber);
            if (bst.insert(newContact)) {
                System.out.println("Contact added successfully!");
                validPhoneNumber = true;
                // Auto-save after adding contact
                saveContactsToFile(bst);
            } else {
                System.out.println("Please try again with a valid phone number.");
            }
        }
    }

    // Enhanced search with suggestions
    private static void smartSearchContact(BinarySearchTree bst, Scanner scanner) {
        System.out.print("Enter name (or part of name) to search: ");
        String searchTerm = scanner.nextLine().trim();
        if (searchTerm.isEmpty()) {
            System.out.println("Search term cannot be empty.");
            return;
        }

        // First try exact match
        Contact exactMatch = bst.search(searchTerm);
        if (exactMatch != null) {
            System.out.println("\n=== Exact Match Found ===");
            System.out.println(exactMatch);
            return;
        }

        // If no exact match, try partial matches (starts with)
        ArrayList<Contact> prefixMatches = bst.searchPartial(searchTerm);

        // Also try contains matches
        ArrayList<Contact> containsMatches = bst.searchContains(searchTerm);

        // Combine results (remove duplicates)
        ArrayList<Contact> allMatches = new ArrayList<>(prefixMatches);
        for (Contact contact : containsMatches) {
            if (!allMatches.contains(contact)) {
                allMatches.add(contact);
            }
        }

        if (allMatches.isEmpty()) {
            System.out.println("No contacts found matching '" + searchTerm + "'.");
            return;
        }

        if (allMatches.size() == 1) {
            System.out.println("\n=== Contact Found ===");
            System.out.println(allMatches.get(0));
        } else {
            System.out.println("\n=== Multiple Matches Found ===");
            System.out.println("Found " + allMatches.size() + " matching contacts:");
            for (int i = 0; i < allMatches.size(); i++) {
                System.out.println((i + 1) + ". " + allMatches.get(i));
            }

            // Allow user to select a specific contact
            System.out.print("\nEnter number to view details (or press Enter to skip): ");
            String selection = scanner.nextLine().trim();
            if (!selection.isEmpty()) {
                try {
                    int index = Integer.parseInt(selection) - 1;
                    if (index >= 0 && index < allMatches.size()) {
                        System.out.println("\n=== Selected Contact ===");
                        System.out.println(allMatches.get(index));
                    } else {
                        System.out.println("Invalid selection.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input.");
                }
            }
        }
    }

    // Enhanced update contact with search suggestions and phone number validation
    private static void updateContact(BinarySearchTree bst, Scanner scanner) {
        System.out.print("Enter name of contact to update: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        Contact contact = bst.search(name);
        if (contact == null) {
            // Try to find suggestions
            ArrayList<Contact> suggestions = bst.searchPartial(name);
            if (suggestions.isEmpty()) {
                suggestions = bst.searchContains(name);
            }

            if (!suggestions.isEmpty()) {
                System.out.println("Contact not found. Did you mean:");
                for (int i = 0; i < Math.min(5, suggestions.size()); i++) {
                    System.out.println((i + 1) + ". " + suggestions.get(i).name);
                }
                System.out.print("Enter number to select (or 0 to cancel): ");
                try {
                    int choice = Integer.parseInt(scanner.nextLine().trim());
                    if (choice > 0 && choice <= suggestions.size()) {
                        contact = suggestions.get(choice - 1);
                        name = contact.name;
                    } else {
                        System.out.println("Update cancelled.");
                        return;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid selection. Update cancelled.");
                    return;
                }
            } else {
                System.out.println("Contact not found.");
                return;
            }
        }

        System.out.println("Current contact: " + contact);

        boolean validPhoneNumber = false;
        while (!validPhoneNumber) {
            System.out.print("Enter new phone number (digits 0-9, * and # only): ");
            String newPhoneNumber = scanner.nextLine().trim();
            if (newPhoneNumber.isEmpty()) {
                System.out.println("Phone number cannot be empty.");
                continue;
            }

            if (bst.update(name, newPhoneNumber)) {
                System.out.println("Contact updated successfully!");
                validPhoneNumber = true;
                // Auto-save after updating contact
                saveContactsToFile(bst);
            } else {
                System.out.println("Please try again with a valid phone number.");
            }
        }
    }

    // Enhanced delete contact with search suggestions
    private static void deleteContact(BinarySearchTree bst, Scanner scanner) {
        System.out.print("Enter name of contact to delete: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        Contact contact = bst.search(name);
        if (contact == null) {
            // Try to find suggestions
            ArrayList<Contact> suggestions = bst.searchPartial(name);
            if (suggestions.isEmpty()) {
                suggestions = bst.searchContains(name);
            }

            if (!suggestions.isEmpty()) {
                System.out.println("Contact not found. Did you mean:");
                for (int i = 0; i < Math.min(5, suggestions.size()); i++) {
                    System.out.println((i + 1) + ". " + suggestions.get(i).name);
                }
                System.out.print("Enter number to select (or 0 to cancel): ");
                try {
                    int choice = Integer.parseInt(scanner.nextLine().trim());
                    if (choice > 0 && choice <= suggestions.size()) {
                        contact = suggestions.get(choice - 1);
                        name = contact.name;
                    } else {
                        System.out.println("Deletion cancelled.");
                        return;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid selection. Deletion cancelled.");
                    return;
                }
            } else {
                System.out.println("Contact not found.");
                return;
            }
        }

        System.out.println("Contact to delete: " + contact);
        System.out.print("Are you sure you want to delete " + name + "? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y") || confirm.equals("yes")) {
            bst.remove(name);
            System.out.println("Contact deleted successfully!");
            // Auto-save after deleting contact
            saveContactsToFile(bst);
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // Display all contacts
    private static void displayAllContacts(BinarySearchTree bst) {
        ArrayList<Contact> contacts = bst.inOrderTraversal();
        if (contacts.isEmpty()) {
            System.out.println("Phonebook is empty.");
        } else {
            System.out.println("=== All Contacts (" + contacts.size() + " total) ===");
            for (Contact contact : contacts) {
                System.out.println(contact);
            }
        }
    }
}