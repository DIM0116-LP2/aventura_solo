package com.lpii.aventura_solo.model.arvore;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AVLtree<T extends Comparable<T>> {

    public static class Node<T extends Comparable<T>> {

        private T data;
        private int height;
        private Node<T> dad;
        private Node<T> l_son;
        private Node<T> r_son;

        public Node(T dt, Node<T> father) {
            this.data = Objects.requireNonNull(dt, "Data cannot be null.");
            this.height = 1;
            this.dad = father;
            this.l_son = null;
            this.r_son = null;

            if (father != null) {
                if (this.data.compareTo(father.data) < 0)
                    father.l_son = this;
                else
                    father.r_son = this;
            }
        }

        //=======Getters
        public T get_data() { return data; }
        public int get_height() { return height; }
        public Node<T> father() { return dad; }
        public Node<T> left() { return l_son; }
        public Node<T> right() { return r_son; }
        public boolean isLeaf() { return l_son == null && r_son == null; }

        //=======Setters
        public void set_lson(Node<T> lson) {
            l_son = lson;
            if (lson != null)
                lson.dad = this;
        }
        public void set_rson(Node<T> rson) {
            r_son = rson;
            if (rson != null)
                rson.dad = this;
        }
        public void set_father(Node<T> father) { dad = father; }
        public void set_height(int h) { height = h; }

    }

    protected static class Rotations {

        public static <T extends Comparable<T>> Node<T> ll(AVLtree<T> tree, Node<T> b) {
            if (b == null || b.left() == null)
                return b;

            Node<T> a = b.left();

            // [ 1 ] Faz o pai de b apontar para a (ou atualiza a raiz da árvore)
            Node<T> b_father = b.father();
            if (b_father != null) {
                if (b_father.left() == b)
                    b_father.set_lson(a);
                else
                    b_father.set_rson(a);
            } else {
                tree.head = a;
                a.set_father(null);
            }

            // [ 2 ] O filho esquerdo de b passa a ser o filho direito de a
            b.set_lson(a.right());

            // [ 3 ] O filho direito de a passa a ser b
            a.set_rson(b);

            // [ 4 ] Atualiza alturas de baixo para cima
            update_height(b);
            update_height(a);

            return a;
        }

        public static <T extends Comparable<T>> Node<T> rr(AVLtree<T> tree, Node<T> a) {
            if (a == null || a.right() == null)
                return a;

            Node<T> b = a.right();

            // [ 1 ] Faz o pai de a apontar para b (ou atualiza a raiz da árvore)
            Node<T> a_father = a.father();
            if (a_father != null) {
                if (a_father.left() == a)
                    a_father.set_lson(b);
                else
                    a_father.set_rson(b);
            } else {
                tree.head = b;
                b.set_father(null);
            }

            // [ 2 ] O filho direito de a passa a ser o filho esquerdo de b
            a.set_rson(b.left());

            // [ 3 ] O filho esquerdo de b passa a ser a
            b.set_lson(a);

            // [ 4 ] Atualiza alturas de baixo para cima
            update_height(a);
            update_height(b);

            return b;
        }

        public static <T extends Comparable<T>> Node<T> rl(AVLtree<T> tree, Node<T> t) {
            ll(tree, t.right());
            return rr(tree, t);
        }

        public static <T extends Comparable<T>> Node<T> lr(AVLtree<T> tree, Node<T> t) {
            rr(tree, t.left());
            return ll(tree, t);
        }

    }

    private Node<T> head;
    private int qnt_nodes;


    //======[ 0 ]=Constructor===============
    public AVLtree() {
        head = null;
        qnt_nodes = 0;
    }


    //======[ 1 ]=Insert====================
    private boolean insert(T key, Node<T> tree) {
        Node<T> future_dad = tree;
        Node<T> aux = tree;
        while (aux != null) {
            int cmp = key.compareTo(aux.get_data());
            if (cmp == 0) {
                return false;
            } else {
                future_dad = aux;
                if (cmp < 0)
                    aux = aux.left();
                else
                    aux = aux.right();
            }
        }

        Node<T> new_n = new Node<>(key, future_dad);

        update_and_balance(new_n);

        return true;
    }

    public boolean insert(T key) {
        Objects.requireNonNull(key, "Key cannot be null.");

        if (this.head == null) {
            Node<T> aux = new Node<>(key, this.head);
            head = aux;
            this.qnt_nodes++;
            return true;
        }

        boolean check = this.insert(key, this.head);
        if (check)
            this.qnt_nodes++;

        return check;
    }


    //======[ 2 ]=Search====================
    private Node<T> search_node(T key) {
        if (key == null)
            return null;

        Node<T> aux = head;
        while (aux != null) {
            int cmp = key.compareTo(aux.get_data());
            if (cmp == 0) {
                return aux;
            } else if (cmp < 0) {
                aux = aux.left();
            } else {
                aux = aux.right();
            }
        }

        return null;
    }

    public boolean search(T key) {
        return this.search_node(key) != null;
    }

    public Node<T> findNode(T key) {
        return this.search_node(key);
    }


    //======[ 3 ]=Remove====================
    private void replace_node(Node<T> target, Node<T> replacement) {
        Node<T> father = target.father();

        if (father == null) { // target é a raiz (head)
            this.head = replacement;
            if (replacement != null)
                replacement.dad = null;
        } else if (father.left() == target) {
            father.set_lson(replacement);
        } else {
            father.set_rson(replacement);
        }
    }

    private Node<T> find_min(Node<T> node) {
        while (node.left() != null)
            node = node.left();
        return node;
    }

    public boolean remove(T key) {
        Node<T> remv = this.search_node(key);
        if (remv == null)
            return false;

        Node<T> rebalance_start;

        // Caso 1: nó folha (sem filhos)
        if (remv.left() == null && remv.right() == null) {
            rebalance_start = remv.father();
            replace_node(remv, null);
        }
        // Caso 2: nó com apenas 1 filho
        else if (remv.left() == null || remv.right() == null) {
            Node<T> child = (remv.left() != null) ? remv.left() : remv.right();
            rebalance_start = remv.father();
            replace_node(remv, child);
        }
        // Caso 3: nó com 2 filhos (substitui pelo sucessor em ordem)
        else {
            Node<T> succ = find_min(remv.right());
            remv.data = succ.get_data();

            // O nó fisicamente removido é o sucessor (que tem no máximo filho à direita)
            rebalance_start = succ.father();
            replace_node(succ, succ.right());
        }

        this.qnt_nodes--;

        if (rebalance_start != null)
            update_and_balance(rebalance_start);

        return true;
    }


    //======[ 4 ]=Balance===================
    private static <T extends Comparable<T>> int node_height(Node<T> n) {
        return (n == null) ? 0 : n.get_height();
    }

    private static <T extends Comparable<T>> void update_height(Node<T> n) {
        if (n != null) {
            int h = 1 + Math.max(node_height(n.left()), node_height(n.right()));
            n.set_height(h);
        }
    }

    private int get_balance_factor(Node<T> n) {
        if (n == null)
            return 0;
        return node_height(n.left()) - node_height(n.right());
    }

    private void update_and_balance(Node<T> node) {
        Node<T> current = node;

        while (current != null) {
            update_height(current);
            int bf = get_balance_factor(current);

            // Subárvore esquerda mais alta (desbalanceamento positivo)
            if (bf > 1) {
                if (get_balance_factor(current.left()) >= 0) {
                    current = Rotations.ll(this, current); // Caso LL
                } else {
                    current = Rotations.lr(this, current); // Caso LR
                }
            }
            // Subárvore direita mais alta (desbalanceamento negativo)
            else if (bf < -1) {
                if (get_balance_factor(current.right()) <= 0) {
                    current = Rotations.rr(this, current); // Caso RR
                } else {
                    current = Rotations.rl(this, current); // Caso RL
                }
            }

            current = current.father();
        }
    }

    //======[ 5 ]=Print=====================
    private void in_order(Node<T> a) {
        if (a != null) {
            in_order(a.left());
            System.out.printf("%s ", a.get_data());
            in_order(a.right());
        }
    }

    public void print() {
        in_order(this.head);
    }

    private void collect_in_order(Node<T> node, List<T> result) {
        if (node != null) {
            collect_in_order(node.left(), result);
            result.add(node.get_data());
            collect_in_order(node.right(), result);
        }
    }

    public List<T> inOrderList() {
        List<T> result = new ArrayList<>();
        collect_in_order(this.head, result);
        return result;
    }

    private void visualize_recursive(Node<T> node, String prefix, boolean is_last, String side) {
        if (node == null)
            return;

        String connector = is_last ? "└── " : "├── ";
        int bf = get_balance_factor(node);
        System.out.printf("%s%s%s: %s (h=%d, fb=%d)%n",
                prefix, connector, side, node.get_data(), node.get_height(), bf);

        String child_prefix = prefix + (is_last ? "    " : "│   ");

        boolean has_right = (node.right() != null);
        boolean has_left = (node.left() != null);

        // Exibe primeiro a subárvore direita e depois a esquerda
        if (has_right) {
            visualize_recursive(node.right(), child_prefix, !has_left, "D");
        }
        if (has_left) {
            visualize_recursive(node.left(), child_prefix, true, "E");
        }
    }

    public void visualize() {
        if (this.head == null) {
            System.out.println("(árvore vazia)");
            return;
        }

        int bf = get_balance_factor(this.head);
        System.out.printf("Raiz: %s (h=%d, fb=%d)%n",
                this.head.get_data(), this.head.get_height(), bf);

        boolean has_right = (this.head.right() != null);
        boolean has_left = (this.head.left() != null);

        if (has_right) {
            visualize_recursive(this.head.right(), "", !has_left, "D");
        }
        if (has_left) {
            visualize_recursive(this.head.left(), "", true, "E");
        }
    }

    //======[ 6 ]=EXTRAS====================
    public Node<T> getRoot() { return this.head; }
    public int get_qnt_nodes() { return this.qnt_nodes; }
    public int get_height() { return node_height(this.head); }

}
