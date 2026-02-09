package com.motiveschina.erp.framework.utils;

import org.apache.commons.lang3.Strings;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Stream;

/**
 * 构造一棵树，使用一趟遍历的算法，不需要递归处理。
 * 构造出来的树可以支持遍历所有节点（按照添加顺序）。
 * 支持 Collection 和 stream API。
 *
 * @param <T>
 */
public class Tree<T extends Tree.TreeNode> extends AbstractCollection<T> {

    private final List<T> roots = new ArrayList<>();

    private final List<T> all = new ArrayList<>();

    public Tree() {
    }

    public Tree(List<T> roots) {
        this.roots.addAll(roots);
    }

    public Stream<T> stream() {
        return roots.stream();
    }

    public List<T> getRoots() {
        return roots;
    }

    public List<T> getAll() {
        return all;
    }

    public Optional<T> getFirstRoot() {
        if (roots.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(roots.get(0));
    }


    @Override
    public boolean add(T node) {

        // 找到节点的父亲
        for (T check : all) {
            if (check.isParentOf(node)) {
                check.addChild(node);
                break;
            }
        }

        //  找到节点的儿子
        for (T check : all) {
            if (check.isChildTo(node)) {
                node.addChild(check);
            }
        }

        //  根节点放入
        if (node.isChildTo(null)) {
            roots.add(node);
        }

        all.add(node);
        return true;
    }

    @Override
    public Iterator<T> iterator() {
        return roots.iterator();
    }

    @Override
    public int size() {
        return all.size();
    }


    public interface TreeNode extends Serializable {
        String getId();

        String getParentId();

        void addChild(TreeNode child);

        Collection<? extends TreeNode> getChildren();

        default boolean isLeaf() {
            return null != getParentId() && (null == getChildren() || getChildren().isEmpty());
        }

        /**
         * 判断一个节点是不是当前节点的子节点
         *
         * @param check 要检查的节点
         */
        default boolean isChildTo(TreeNode check) {
            if (null == check) {
                return this.getParentId() == null;
            }
            return Strings.CS.equals(this.getParentId(), check.getId());
        }

        /**
         * 判断一个节点是不是当前节点的父节点
         *
         * @param check 要检查的节点
         */
        default boolean isParentOf(TreeNode check) {
            return Strings.CS.equals(this.getId(), check.getParentId());
        }
    }
}
