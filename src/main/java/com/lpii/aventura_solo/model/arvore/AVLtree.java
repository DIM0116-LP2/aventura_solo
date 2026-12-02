package com.btrees;

public class AVLtree{

    protected class Node{

        private int data;   //<--- trocar o tipo pra T dps
        private int height;
        private Node dad;
        private Node l_son;
        private Node r_son;

        public Node(int dt, Node father){
            this.data = dt;
            this.height = 1;
            this.dad = father;
            this.l_son = null;
            this.r_son = null;

            if (father != null){
                if (this.data < father.data)
                    father.l_son = this;
                else
                    father.r_son = this;
            }

        }

        //=======Getters
        public int get_data(){ return data; }
        public int get_height(){ return height; }
        public Node father(){ return dad; }
        public Node left(){ return l_son; }
        public Node right(){ return r_son; }

        //=======Setters
        public void set_lson(Node lson){
            l_son = lson;
            if (lson != null)
                lson.dad = this;
        }
        public void set_rson(Node rson){
            r_son = rson;
            if (rson != null)
                rson.dad = this;
        }
        public void set_father(Node father) { dad = father; }
        public void set_height(int h){ height = h; }

    }

    protected static class Rotations {

        public static Node ll(AVLtree tree, Node b) {
                if (b == null || b.left() == null)
                    return b;

                Node a = b.left();

                // [ 1 ] Faz o pai de b apontar para a (ou atualiza a raiz da árvore)
                Node b_father = b.father();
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

            public static Node rr(AVLtree tree, Node a) {
                if (a == null || a.right() == null)
                    return a;

                Node b = a.right();

                // [ 1 ] Faz o pai de a apontar para b (ou atualiza a raiz da árvore)
                Node a_father = a.father();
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

            public static Node rl(AVLtree tree, Node t) {
                ll(tree, t.right());
                return rr(tree, t);
            }

            public static Node lr(AVLtree tree, Node t) {
                rr(tree, t.left());
                return ll(tree, t);
            }

    }

    private Node head;
    private int qnt_nodes;


    //======[ 0 ]=Constructor===============
    public AVLtree(){
        head = null;
        qnt_nodes = 0;
    }


    //======[ 1 ]=Insert====================
    private boolean insert(int key, Node tree){
        Node future_dad = tree;
        Node aux = tree;
        while (aux != null){
            if (aux.get_data() == key){
                return false;
            }
            else{
                future_dad = aux;
                if (key < aux.get_data())
                    aux = aux.left();
                else if (key > aux.get_data())
                    aux = aux.right();
            }
        }

        Node new_n = new Node(key, future_dad);

        update_and_balance(new_n); //<--still needs to be defined

        return true;
    }
    public boolean insert(int key){
        if (this.head == null){
            Node aux = new Node(key, this.head);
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
    private Node search_node(int key){
        Node aux = head;
        while(aux != null){
            if (aux.get_data() == key){
                return aux;
            }
            else{
                if (key < aux.get_data())
                    aux = aux.left();
                else if (key > aux.get_data())
                    aux = aux.right();
            }
        }

        return aux;
    }
    public boolean search(int key){
        Node aux = this.search_node(key);
        if (aux == null)
            return false;

        return true;
    }


    //======[ 3 ]=Remove====================
    private void replace_node(Node target, Node replacement){
        Node father = target.father();

        if (father == null){ // target é a raiz (head)
            this.head = replacement;
            if (replacement != null)
                replacement.dad = null;
        }
        else if (father.left() == target){
            father.set_lson(replacement);
        }
        else{
            father.set_rson(replacement);
        }
    }
    private Node find_min(Node node){
        while (node.left() != null)
            node = node.left();
        return node;
    }
    public boolean remove(int key){
        Node remv = this.search_node(key);
        if (remv == null)
            return false;

        Node rebalance_start;

        // Caso 1: nó folha (sem filhos)
        if (remv.left() == null && remv.right() == null){
            rebalance_start = remv.father();
            replace_node(remv, null);
        }
        // Caso 2: nó com apenas 1 filho
        else if (remv.left() == null || remv.right() == null){
            Node child = (remv.left() != null) ? remv.left() : remv.right();
            rebalance_start = remv.father();
            replace_node(remv, child);
        }
        // Caso 3: nó com 2 filhos (substitui pelo sucessor em ordem)
        else{
            Node succ = find_min(remv.right());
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


    //======[ 4 ]=Balance=================== the thing about this function is that
    //                                       there's a need to update the height
    private static int node_height(Node n) {
        return (n == null) ? 0 : n.get_height();
    }
    private static void update_height(Node n) {
        if (n != null) {
            int h = 1 + Math.max(node_height(n.left()), node_height(n.right()));
            n.set_height(h);
        }
    }
    private int get_balance_factor(Node n) {
        if (n == null)
            return 0;
        return node_height(n.left()) - node_height(n.right());
    }
    private void update_and_balance(Node node) {
        Node current = node;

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
    private void in_order(Node a){
        if (a != null){
            in_order(a.left());
            System.out.printf("%d ", a.get_data());
            in_order(a.right());
        }
    }
    public void print(){
        in_order(this.head);
    }
    private void visualize_recursive(Node node, String prefix, boolean is_last, String side) {
        if (node == null)
            return;

        String connector = is_last ? "└── " : "├── ";
        int bf = get_balance_factor(node);
        System.out.printf("%s%s%s: %d (h=%d, fb=%d)%n",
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
        System.out.printf("Raiz: %d (h=%d, fb=%d)%n",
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
    public int get_qnt_nodes(){ return this.qnt_nodes; }
    public int get_height() { return node_height(this.head); }

}
