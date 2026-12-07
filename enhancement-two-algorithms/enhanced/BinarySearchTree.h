//============================================================================
// Name        : BinarySearchTree.h
// Author      : Sabrina Simmons
// Description : An ordinary binary search tree with no balancing, used only
//               by the benchmark as a comparison for the AVL tree. When keys
//               arrive in sorted order, every new node becomes the right
//               child of the last one, and the tree degrades into a linked
//               list with O(n) search time.
//============================================================================

#ifndef BINARY_SEARCH_TREE_H
#define BINARY_SEARCH_TREE_H

#include <queue>
#include <utility>
#include <vector>

template <typename Key, typename Value>
class BinarySearchTree {
public:
    BinarySearchTree() = default;

    // Copying is not needed and would be unsafe with raw pointers
    BinarySearchTree(const BinarySearchTree&) = delete;
    BinarySearchTree& operator=(const BinarySearchTree&) = delete;

    ~BinarySearchTree() {
        // Deletes nodes with an explicit stack instead of recursion. A
        // degenerate tree can be thousands of levels deep, and recursive
        // deletion at that depth could overflow the call stack and crash.
        std::vector<Node*> pending;
        if (root != nullptr) {
            pending.push_back(root);
        }
        while (!pending.empty()) {
            Node* node = pending.back();
            pending.pop_back();
            if (node->left != nullptr) {
                pending.push_back(node->left);
            }
            if (node->right != nullptr) {
                pending.push_back(node->right);
            }
            delete node;
        }
    }

    // Iterative for the same reason as the destructor: no deep recursion
    bool insert(const Key& key, const Value& value) {
        Node** link = &root;
        while (*link != nullptr) {
            if (key < (*link)->key) {
                link = &(*link)->left;
            }
            else if ((*link)->key < key) {
                link = &(*link)->right;
            }
            else {
                return false;
            }
        }
        *link = new Node(key, value);
        return true;
    }

    const Value* find(const Key& key) const {
        const Node* current = root;
        while (current != nullptr) {
            if (key < current->key) {
                current = current->left;
            }
            else if (current->key < key) {
                current = current->right;
            }
            else {
                return &current->value;
            }
        }
        return nullptr;
    }

    // Height measured level by level (breadth-first), again avoiding recursion
    int height() const {
        if (root == nullptr) {
            return 0;
        }
        int levels = 0;
        std::queue<const Node*> level;
        level.push(root);
        while (!level.empty()) {
            levels++;
            size_t width = level.size();
            for (size_t i = 0; i < width; i++) {
                const Node* node = level.front();
                level.pop();
                if (node->left != nullptr) {
                    level.push(node->left);
                }
                if (node->right != nullptr) {
                    level.push(node->right);
                }
            }
        }
        return levels;
    }

private:
    struct Node {
        Key key;
        Value value;
        Node* left;
        Node* right;

        Node(const Key& k, const Value& v) : key(k), value(v), left(nullptr), right(nullptr) {}
    };

    Node* root = nullptr;
};

#endif