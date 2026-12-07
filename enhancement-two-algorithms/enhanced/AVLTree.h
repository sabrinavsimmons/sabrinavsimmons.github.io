//============================================================================
// Name        : AVLTree.h
// Author      : Sabrina Simmons
// Description : A self-balancing binary search tree (AVL tree) written from
//               scratch to replace std::map. After every insertion, each
//               node on the path back to the root checks its balance factor
//               and performs a rotation if one side has grown more than one
//               level taller than the other. This keeps the height at
//               O(log n), so insert and find stay O(log n) even when the
//               input arrives already sorted.
//============================================================================

#ifndef AVL_TREE_H
#define AVL_TREE_H

#include <algorithm>
#include <cstdlib>
#include <functional>
#include <memory>

template <typename Key, typename Value>
class AVLTree {
public:
    AVLTree() = default;

    // Inserts a key and value. Returns false, and changes nothing, if the
    // key is already in the tree, so a duplicate can never overwrite data.
    bool insert(const Key& key, const Value& value) {
        bool inserted = false;
        root = insert(std::move(root), key, value, inserted);
        if (inserted) {
            count++;
        }
        return inserted;
    }

    // Returns a pointer to the value for a key, or nullptr if it is not found.
    // Each step moves one level down, so the search takes O(log n) time.
    const Value* find(const Key& key) const {
        const Node* current = root.get();
        while (current != nullptr) {
            if (key < current->key) {
                current = current->left.get();
            }
            else if (current->key < key) {
                current = current->right.get();
            }
            else {
                return &current->value;
            }
        }
        return nullptr;
    }

    // Visits every value in sorted key order (an in-order traversal), O(n)
    void inOrder(const std::function<void(const Value&)>& visit) const {
        inOrder(root.get(), visit);
    }

    // Removes everything, so the tree can be reloaded
    void clear() {
        root.reset();
        count = 0;
        rotationCount = 0;
    }

    size_t size() const { return count; }
    bool empty() const { return count == 0; }
    int height() const { return heightOf(root.get()); }

    // How many rotations have been needed to keep the tree balanced
    size_t rotations() const { return rotationCount; }

    // Verifies the AVL property at every node: the left and right heights
    // never differ by more than one. Used by the benchmark as a self-check.
    bool isBalanced() const {
        return checkBalance(root.get()) >= 0;
    }

private:
    struct Node {
        Key key;
        Value value;
        int height;
        std::unique_ptr<Node> left;
        std::unique_ptr<Node> right;

        Node(const Key& k, const Value& v) : key(k), value(v), height(1) {}
    };

    std::unique_ptr<Node> root;
    size_t count = 0;
    size_t rotationCount = 0;

    static int heightOf(const Node* node) {
        return node == nullptr ? 0 : node->height;
    }

    static void updateHeight(Node* node) {
        node->height = 1 + std::max(heightOf(node->left.get()), heightOf(node->right.get()));
    }

    // Positive means the left side is taller; negative means the right side is
    static int balanceFactor(const Node* node) {
        return heightOf(node->left.get()) - heightOf(node->right.get());
    }

    // Right rotation: the left child moves up to take this node's place,
    // this node becomes the child's right child, and the child's old right
    // subtree moves over to become this node's left subtree
    std::unique_ptr<Node> rotateRight(std::unique_ptr<Node> node) {
        std::unique_ptr<Node> child = std::move(node->left);
        node->left = std::move(child->right);
        updateHeight(node.get());
        child->right = std::move(node);
        updateHeight(child.get());
        rotationCount++;
        return child;
    }

    // Left rotation: the mirror image of rotateRight
    std::unique_ptr<Node> rotateLeft(std::unique_ptr<Node> node) {
        std::unique_ptr<Node> child = std::move(node->right);
        node->right = std::move(child->left);
        updateHeight(node.get());
        child->left = std::move(node);
        updateHeight(child.get());
        rotationCount++;
        return child;
    }

    // Restores balance at one node, choosing among the four AVL cases
    std::unique_ptr<Node> rebalance(std::unique_ptr<Node> node) {
        updateHeight(node.get());
        int balance = balanceFactor(node.get());

        if (balance > 1) {
            // Left-right case: first rotate the left child, then this node
            if (balanceFactor(node->left.get()) < 0) {
                node->left = rotateLeft(std::move(node->left));
            }
            // Left-left case
            return rotateRight(std::move(node));
        }
        if (balance < -1) {
            // Right-left case: first rotate the right child, then this node
            if (balanceFactor(node->right.get()) > 0) {
                node->right = rotateRight(std::move(node->right));
            }
            // Right-right case
            return rotateLeft(std::move(node));
        }
        return node;
    }

    // Recursion depth is bounded by the tree height, which the AVL property
    // keeps at O(log n), so deep input cannot overflow the call stack
    std::unique_ptr<Node> insert(std::unique_ptr<Node> node, const Key& key,
        const Value& value, bool& inserted) {
        if (node == nullptr) {
            inserted = true;
            return std::unique_ptr<Node>(new Node(key, value));
        }
        if (key < node->key) {
            node->left = insert(std::move(node->left), key, value, inserted);
        }
        else if (node->key < key) {
            node->right = insert(std::move(node->right), key, value, inserted);
        }
        else {
            // Duplicate key: leave the existing entry unchanged
            return node;
        }
        return rebalance(std::move(node));
    }

    static void inOrder(const Node* node, const std::function<void(const Value&)>& visit) {
        if (node == nullptr) {
            return;
        }
        inOrder(node->left.get(), visit);
        visit(node->value);
        inOrder(node->right.get(), visit);
    }

    // Returns the subtree height if it is balanced, or -1 if any node is not
    static int checkBalance(const Node* node) {
        if (node == nullptr) {
            return 0;
        }
        int left = checkBalance(node->left.get());
        int right = checkBalance(node->right.get());
        if (left < 0 || right < 0 || std::abs(left - right) > 1) {
            return -1;
        }
        return 1 + std::max(left, right);
    }
};

#endif